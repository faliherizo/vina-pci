// Annexe 7.00, critères prouvés ici : A.7.5 (matrice e2e/donnees/exigences-fonctionnelles.json).
import { expect, test, type APIRequestContext } from "../src/session";
import {
  catalogueFixe, creerIndicateur, declarerCas, designerProgrammes, envoyerHl7, installationFixe, nomUnique, patientDuDossier,
  valeurDuCatalogue, valeurUnique,
} from "../src/api";
import { verifierConformite } from "../src/conformite";
import { A15, messageHl7, ST02, ST03, ST04, ST16 } from "../src/donnees";

/** Programme de ST-02 désigné et un indicateur rapporté aux patients-jours (Arrange par l'API) ; rend le programme et le code. */
async function indicateur(request: APIRequestContext): Promise<{ readonly programme: string; readonly code: string }> {
  const programmes = await catalogueFixe(request, A15.tenant, ST03.programmes.catalogue.code, ST03.programmes.catalogue.libelle);
  const programme = await valeurDuCatalogue({ api: request, tenant: A15.tenant, catalogue: programmes }, ST02.programme);
  await designerProgrammes(request, A15.tenant, programmes);
  const code = valeurUnique(A15.indicateur.gabaritCode);
  await creerIndicateur(request, A15.tenant, { code, libelles: { "fr-CA": A15.indicateur.libelle }, formule: { programmeId: programme,
    etats: [], denominateur: "PATIENTS_JOURS", multiplicateur: A15.indicateur.multiplicateur } });
  return { programme, code };
}

/** Patiente admise en médecine interne par l'admission enrichie de ST-16 a, et un cas déclaré pendant son séjour. */
async function casPendantLeSejour(request: APIRequestContext, programme: string): Promise<void> {
  const installation = await installationFixe(request, A15.tenant, { ...ST16.installation, unites: [ST04.unites.urgence],
    connecteur: { code: ST16.connecteur.code, nom: ST04.connecteur.nom, systemeSource: ST04.connecteur.systemeSource,
      typeDossier: ST04.connecteur.typeDossier, typeProvincial: ST04.connecteur.typeProvincial } });
  const dossier = valeurUnique(ST04.patient.gabaritDossier);
  await envoyerHl7(request, A15.tenant, ST16.connecteur.code, messageHl7(ST16.admission, { dossier, nom: nomUnique(ST04.patient.nom),
    prenom: ST04.patient.prenom, naissance: ST04.patient.naissance, visite: valeurUnique(ST04.visite.gabaritNumero),
    controle: valeurUnique("A15-######") }));
  const patientId = await patientDuDossier(request, A15.tenant, dossier) ?? "";
  await declarerCas(request, A15.tenant, { patientId, programmeId: programme, installationId: installation, debut: A15.debutCas });
}

/** A.1.5 / A.4.5 — taux ventilé par axe clinique ; scénarios : e2e/scenarios/a15-ventilation-specialite.md. */
test.describe("A.1.5 — taux ventilé par spécialité", () => {
  test("le taux de l'indicateur se ventile par spécialité du séjour", async ({ page, request }) => {
    // Arrange
    const { programme, code } = await indicateur(request);
    await casPendantLeSejour(request, programme);
    await page.goto("/analytique/rapports");
    const formulaire = page.getByRole("form", { name: "Taux d'un indicateur" });
    await formulaire.getByLabel("Indicateur").selectOption({ label: `${code} — ${A15.indicateur.libelle}` });
    await formulaire.getByLabel("Installation", { exact: true }).selectOption({ label: `${ST16.installation.code} — ${ST16.installation.nom}` });
    await formulaire.getByLabel("Premier jour").fill(A15.periode.debut);
    await formulaire.getByLabel("Dernier jour").fill(A15.periode.fin);
    await formulaire.getByLabel("Ventiler par").selectOption({ label: A15.axe });

    // Act
    await formulaire.getByRole("button", { name: "Calculer" }).click();

    // Assert
    const tableau = page.getByRole("table", { name: A15.attendus.tableau });
    await expect(tableau.getByRole("rowheader", { name: A15.attendus.specialite })).toBeVisible();
    await verifierConformite(page);
  });
});
