import { expect, test, type APIRequestContext } from "../src/session";
import {
  ADRESSE_API, catalogueFixe, envoyerHl7, installationFixe, jeton, nomUnique, patientDuDossier, valeurDuCatalogue, valeurFixe, valeurUnique,
} from "../src/api";
import { joursAvant } from "../src/aides";
import { verifierConformite } from "../src/conformite";
import { messageHl7, ST04, ST51 } from "../src/donnees";

const hl7 = (jour: string, heure: string): string => `${jour.replace(/-/g, "")}${heure}`;

/** Types et motifs de précaution de ST-04, désignés pour le tenant (même désignation pour tous les tirs) ; renvoie type et motif. */
async function precautionsDesignees(request: APIRequestContext) {
  const { catalogues, valeurs } = ST04;
  const types = await catalogueFixe(request, ST51.tenant, catalogues.types.code, catalogues.types.libelle);
  const motifs = await catalogueFixe(request, ST51.tenant, catalogues.motifs.code, catalogues.motifs.libelle);
  const levees = await catalogueFixe(request, ST51.tenant, catalogues.motifsLevee.code, catalogues.motifsLevee.libelle);
  const type = await valeurDuCatalogue({ api: request, tenant: ST51.tenant, catalogue: types }, valeurs.type);
  const motif = await valeurDuCatalogue({ api: request, tenant: ST51.tenant, catalogue: motifs }, valeurs.motif);
  await valeurDuCatalogue({ api: request, tenant: ST51.tenant, catalogue: levees }, valeurs.motifLevee);
  const designation = await request.post(`${ADRESSE_API}/api/v1/precaution/parametres`, {
    headers: { Authorization: `Bearer ${jeton(ST51.tenant)}` },
    data: { catalogueTypesId: types, catalogueMotifsId: motifs, catalogueMotifsLeveeId: levees } });
  if (designation.status() !== 204) throw new Error(`Désignation refusée : ${String(designation.status())}`);
  return { type, motif };
}

/** Patient fictif admis par l'ADT du connecteur eRDV, puis placé sous précautions depuis la veille ; renvoie ses champs HL7. */
async function usagerSousPrecautions(request: APIRequestContext) {
  const installation = await installationFixe(request, ST51.tenant, { ...ST51.installation, connecteur: ST51.connecteur });
  const { type, motif } = await precautionsDesignees(request);
  const sexes = await catalogueFixe(request, ST51.tenant, ST51.sexe.catalogue, ST51.sexe.libelleCatalogue);
  await valeurFixe({ api: request, tenant: ST51.tenant, catalogue: sexes }, ST51.sexe, ST51.connecteur.systemeSource);
  const champs = { dossier: valeurUnique(ST51.patient.gabaritDossier), nam: valeurUnique(ST51.patient.gabaritNam),
    nom: nomUnique(ST51.patient.nom), prenom: ST51.patient.prenom, naissance: ST51.patient.naissance };
  const admission = await envoyerHl7(request, ST51.tenant, ST51.connecteur.code, messageHl7(ST51.admission, { ...champs,
    visite: valeurUnique("VE-######"), moment: hl7(joursAvant(1), "0800"), controle: valeurUnique("EA-######") }));
  if (admission.status() !== 200) throw new Error(`Admission refusée : ${String(admission.status())}`);
  const patient = await patientDuDossier(request, ST51.tenant, champs.dossier);
  if (patient === undefined) throw new Error(`Patient admis introuvable ; accusé de l'admission : ${await admission.text()}`);
  const precaution = await request.post(`${ADRESSE_API}/api/v1/patients/${patient}/precautions`, {
    headers: { Authorization: `Bearer ${jeton(ST51.tenant)}` },
    data: { installationId: installation, typeId: type, motifId: motif, debut: `${joursAvant(1)}T09:00` } });
  if (precaution.status() !== 201) throw new Error(`Précaution refusée : ${String(precaution.status())} ${await precaution.text()}`);
  return { champs, patient };
}

/** Rendez-vous eRDV du lendemain (fuseau de la plateforme) : en tête de la liste triée par date-heure. */
function rendezVous(champs: Readonly<Record<string, string>>, cible: { readonly evenement: string; readonly rendezVous: string;
  readonly clinique: string }): string {
  return messageHl7(ST51.rendezVous, { ...champs, ...cible, debut: hl7(joursAvant(-1), "0005"), moment: hl7(joursAvant(0), "0000"),
    controle: valeurUnique("ER-######") });
}

/**
 * ST-51 — rendez-vous eRDV (HL7 SIU) d'un usager sous précautions : la page « Porteurs attendus en clinique » le présente, avec la
 * clinique et le lien vers la fiche, sans renseignement nominatif ; l'annulation (S15) le retire.
 */
test.describe("ST-51 — porteurs attendus en clinique", () => {
  test("un S12 pour un usager sous précautions figure parmi les porteurs attendus (CA-1, CA-5, CA-8)", async ({ page, request }) => {
    // Arrange
    const { champs, patient } = await usagerSousPrecautions(request);
    const cible = { evenement: "S12", rendezVous: valeurUnique(ST51.gabaritRendezVous), clinique: valeurUnique(ST51.gabaritClinique) };
    await envoyerHl7(request, ST51.tenant, ST51.connecteur.code, rendezVous(champs, cible));

    // Act
    await page.goto("/parcours/rendez-vous-attendus");

    // Assert
    await expect(page.getByRole("heading", { level: 1, name: ST51.attendus.titre })).toBeVisible();
    const rangee = page.getByRole("row", { name: new RegExp(cible.clinique) });
    await expect(rangee).toContainText(ST51.installation.code);
    await expect(rangee.getByRole("link", { name: ST51.attendus.fiche })).toHaveAttribute("href", `/patients/${patient}`);
    await expect(rangee).not.toContainText(champs.nom);
    await verifierConformite(page);
  });

  test("l'annulation (S15) retire le rendez-vous des porteurs attendus (CA-4)", async ({ page, request }) => {
    // Arrange
    const { champs } = await usagerSousPrecautions(request);
    const cible = { rendezVous: valeurUnique(ST51.gabaritRendezVous), clinique: valeurUnique(ST51.gabaritClinique) };
    await envoyerHl7(request, ST51.tenant, ST51.connecteur.code, rendezVous(champs, { ...cible, evenement: "S12" }));
    await envoyerHl7(request, ST51.tenant, ST51.connecteur.code, rendezVous(champs, { ...cible, evenement: "S15" }));

    // Act
    await page.goto("/parcours/rendez-vous-attendus");

    // Assert
    await expect(page.getByRole("status").filter({ hasText: new RegExp(ST51.attendus.listeLue) })).toBeVisible();
    await expect(page.getByRole("row", { name: new RegExp(cible.clinique) })).toHaveCount(0);
  });
});
