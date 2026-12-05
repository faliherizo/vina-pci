import { expect, test, type APIRequestContext } from "../src/session";
import {
  ADRESSE_API, casDeclaresDuPatient, catalogueFixe, deciderCas, declarerCas, envoyerHl7, installationFixe, jeton, nomUnique, patientDuDossier,
  valeurFixe, valeurUnique,
} from "../src/api";
import { messageHl7, ST01BIS, ST44 } from "../src/donnees";
import { preparerWorkflow, transmissionsDuCas, type Workflow } from "../src/transmissions";

const SIMULATEURS = ST44.simulateurs ?? "";

/** Mode du simulateur SI-SPIN (accepter, refuser, indisponible) : un état partagé, d'où une seule largeur et l'ordre en série. */
async function modeSiSpin(api: APIRequestContext, mode: string): Promise<void> {
  const reponse = await api.post(`${SIMULATEURS}/_essai/mode`, { data: { destination: "si-spin", mode, texte: ST44.refus } });
  expect(reponse.ok()).toBe(true);
}

/**
 * Patient admis par l'engin d'interface (dossier, NAM, date de naissance, sexe : ce que SI-SPIN exige), cas déclaré puis confirmé. Le
 * sexe PID-8 se traduit par la correspondance du système source (ST-13 bis) : sans elle, l'admission part en exception.
 */
async function casConfirme(api: APIRequestContext, workflow: Workflow): Promise<string> {
  const installation = await installationFixe(api, ST44.tenant, { ...ST44.installation, connecteur: { ...ST44.connecteur } });
  const sexes = await catalogueFixe(api, ST44.tenant, ST01BIS.sexe.catalogue.code, ST01BIS.sexe.catalogue.libelle);
  await valeurFixe({ api, tenant: ST44.tenant, catalogue: sexes }, ST01BIS.sexe.valeur, ST44.connecteur.systemeSource);
  const dossier = valeurUnique(ST44.patient.gabaritDossier);
  const accuse = await envoyerHl7(api, ST44.tenant, ST44.connecteur.code, messageHl7(ST44.admission, { dossier, nam: valeurUnique(ST44.patient.gabaritNam),
    nom: nomUnique(ST44.patient.nom), prenom: ST44.patient.prenom, naissance: ST44.patient.naissance, visite: valeurUnique(ST44.visite.gabaritNumero),
    controle: valeurUnique("ST44-######") }));
  expect(await accuse.json(), "admission traitée par l'engin d'interface").toMatchObject({ statut: "TRAITE" });
  const patient = await patientDuDossier(api, ST44.tenant, dossier);
  if (patient === undefined) throw new Error("Patient admis introuvable");
  const cas = await declarerCas(api, ST44.tenant, { patientId: patient, programmeId: workflow.programme, installationId: installation,
    debut: ST44.debut });
  const [declare] = await casDeclaresDuPatient(api, ST44.tenant, patient);
  const decision = await deciderCas(api, ST44.tenant, cas, { version: declare?.version, etatId: workflow.confirme, motifId: workflow.motif });
  expect(decision.status()).toBe(204);
  return cas;
}

/** Déclencheur de ST-07 a (état confirmé, programme de ST-02), le même que celui que pose st07a-transmissions : aucun conflit. */
async function designer(api: APIRequestContext, workflow: Workflow): Promise<void> {
  const reponse = await api.post(`${ADRESSE_API}/api/v1/transmissions/designation`, { headers: { Authorization: `Bearer ${jeton(ST44.tenant)}` },
    data: { etatDeclencheur: workflow.confirme, programmes: [workflow.programme], portagesVersAdmission: true } });
  expect(reponse.status()).toBe(204);
}

test.describe("ST-44 — simulateur SI-SPIN : la décision d'un cas est transmise et accusée", () => {
  test.describe.configure({ mode: "serial", timeout: ST44.delaiDistributionMs + 60_000 });
  test.skip(SIMULATEURS === "", "pile lancée sans le profil « simulateurs » (PCI_E2E_SIMULATEURS absent)");
  test.skip(({ viewport }) => viewport?.width !== 1280, "mode du simulateur commun à la pile : une seule largeur");

  test.afterAll(async ({ request }) => {
    await modeSiSpin(request, "accepter");
  });

  test("un message conforme est accepté (MSA AA) : la transmission passe à TRANSMISE (B.7.3, ADR 0022)", async ({ request }) => {
    // Arrange
    await modeSiSpin(request, "accepter");
    const workflow = await preparerWorkflow(request, ST44.tenant);
    await designer(request, workflow);

    // Act
    const cas = await casConfirme(request, workflow);

    // Assert
    await expect(async () => {
      expect(await transmissionsDuCas(request, ST44.tenant, cas)).toEqual([expect.objectContaining({ statut: "TRANSMISE", destination: "SI_SPIN" })]);
    }).toPass({ timeout: ST44.delaiDistributionMs });
    const journal = (await (await request.get(`${SIMULATEURS}/_essai/journal`)).json()) as { elements: { type: string; issue: string }[] };
    expect(journal.elements).toContainEqual(expect.objectContaining({ type: "ORU^R01", issue: "AA" }));
  });

  test("un refus de SI-SPIN (MSA AE) met la transmission en exception avec le motif reçu", async ({ request }) => {
    // Arrange
    await modeSiSpin(request, "refuser");
    const workflow = await preparerWorkflow(request, ST44.tenant);
    await designer(request, workflow);

    // Act
    const cas = await casConfirme(request, workflow);

    // Assert
    await expect(async () => {
      expect(await transmissionsDuCas(request, ST44.tenant, cas)).toEqual([expect.objectContaining({ statut: "EXCEPTION", motif: ST44.refus })]);
    }).toPass({ timeout: ST44.delaiDistributionMs });
  });
});
