import { expect, test, type APIRequestContext } from "../src/session";
import {
  ADRESSE_API, catalogueFixe, envoyerHl7, installationFixe, jeton, nomUnique, patientDuDossier, valeurDuCatalogue, valeurUnique,
} from "../src/api";
import { joursAvant } from "../src/aides";
import { EF006, messageHl7, ST04, ST05 } from "../src/donnees";
import { designerDeclencheur, preparerWorkflow, transmissionsDe } from "../src/transmissions";

const autorisation = () => ({ Authorization: `Bearer ${jeton(EF006.tenant)}` });

/** Agents et motifs de fin de ST-05 désignés (la désignation à l'écran est prouvée par ST-05) ; rend l'agent et le motif. */
async function parametresAlertes(request: APIRequestContext): Promise<{ readonly agent: string; readonly motif: string }> {
  const agents = await catalogueFixe(request, EF006.tenant, ST05.catalogues.agents.code, ST05.catalogues.agents.libelle);
  const agent = await valeurDuCatalogue({ api: request, tenant: EF006.tenant, catalogue: agents }, ST05.agent);
  const motifs = await catalogueFixe(request, EF006.tenant, ST05.catalogues.motifsFin.code, ST05.catalogues.motifsFin.libelle);
  const motif = await valeurDuCatalogue({ api: request, tenant: EF006.tenant, catalogue: motifs }, ST05.motifFin);
  const designation = await request.post(`${ADRESSE_API}/api/v1/alertes/parametres`, { headers: autorisation(),
    data: { catalogueAgentsId: agents, catalogueMotifsFinId: motifs } });
  expect([200, 204]).toContain(designation.status());
  return { agent, motif };
}

/** Patient fictif admis à l'urgence par le connecteur de ST-05, séjour en cours ; rend son identifiant. */
async function patientHospitalise(request: APIRequestContext): Promise<string> {
  const connecteur = ST05.connecteur.code;
  await installationFixe(request, EF006.tenant, { ...ST05.installation, unites: [ST04.unites.urgence, ST04.unites.medecine],
    connecteur: { code: connecteur, nom: ST04.connecteur.nom, systemeSource: ST04.connecteur.systemeSource,
      typeDossier: ST04.connecteur.typeDossier, typeProvincial: ST04.connecteur.typeProvincial } });
  const dossier = valeurUnique(ST04.patient.gabaritDossier);
  await envoyerHl7(request, EF006.tenant, connecteur, messageHl7(ST04.admission, { dossier, nam: valeurUnique(ST04.patient.gabaritNam),
    nom: nomUnique(ST04.patient.nom), prenom: ST04.patient.prenom, naissance: ST04.patient.naissance,
    visite: valeurUnique(ST04.visite.gabaritNumero), controle: valeurUnique("EF006-######"), unite: ST04.unites.urgence.code,
    moment: ST04.moments.admissionHull }));
  const patient = await patientDuDossier(request, EF006.tenant, dossier);
  if (patient === undefined) throw new Error("Patient admis introuvable par son dossier");
  return patient;
}

/** Renvoi activé, patient hospitalisé : déclare un portage par l'API ; rend le patient, le portage et le motif de fin. */
async function portageDeclare(request: APIRequestContext): Promise<{ patient: string; portage: string; motif: string }> {
  await designerDeclencheur(request, EF006.tenant, await preparerWorkflow(request, EF006.tenant));
  const { agent, motif } = await parametresAlertes(request);
  const patient = await patientHospitalise(request);
  const reponse = await request.post(`${ADRESSE_API}/api/v1/patients/${patient}/portages`, { headers: autorisation(),
    data: { agentId: agent, debut: joursAvant(EF006.joursDepuisPortage) } });
  expect(reponse.status()).toBe(201);
  return { patient, portage: ((await reponse.json()) as { id: string }).id, motif };
}

/**
 * EF-006, A.4.3 (ST-28) — le porteur est suivi tout au long de son parcours, y compris par le système d'admission : la déclaration
 * puis la levée du portage y sont renvoyées ; scénarios : e2e/scenarios/exigences-st62.md.
 */
test.describe("EF-006 — statut de porteur renvoyé au système d'admission", () => {
  test("un portage déclaré pendant le séjour prépare une transmission « Statut de porteur » vers l'admission (CA-1)", async ({ request }) => {
    // Arrange
    await designerDeclencheur(request, EF006.tenant, await preparerWorkflow(request, EF006.tenant));
    const { agent } = await parametresAlertes(request);
    const patient = await patientHospitalise(request);

    // Act
    const reponse = await request.post(`${ADRESSE_API}/api/v1/patients/${patient}/portages`, { headers: autorisation(),
      data: { agentId: agent, debut: joursAvant(EF006.joursDepuisPortage) } });

    // Assert
    expect(reponse.status()).toBe(201);
    const portage = ((await reponse.json()) as { id: string }).id;
    expect(await transmissionsDe(request, EF006.tenant, { nature: EF006.attendus.nature, objet: portage }))
      .toEqual([expect.objectContaining({ destination: EF006.attendus.destination, statut: expect.stringMatching(EF006.attendus.statut) })]);
  });

  test("la levée du portage prépare une seconde transmission vers l'admission (CA-2)", async ({ request }) => {
    // Arrange
    const { patient, portage, motif } = await portageDeclare(request);

    // Act
    const levee = await request.post(`${ADRESSE_API}/api/v1/patients/${patient}/portages/${portage}/levee`, { headers: autorisation(),
      data: { fin: joursAvant(0), motifFinId: motif } });

    // Assert
    expect([200, 204]).toContain(levee.status());
    expect(await transmissionsDe(request, EF006.tenant, { nature: EF006.attendus.nature, objet: portage })).toHaveLength(2);
  });
});
