// Annexe 7.00, critères prouvés ici : A.4.2, A.7.6 (matrice e2e/donnees/exigences-fonctionnelles.json).
import { expect, test, type APIRequestContext, type Page } from "../src/session";
import {
  catalogueFixe, envoyerHl7, installationFixe, nomUnique, patientDuDossier, valeurDuCatalogue, valeurUnique,
} from "../src/api";
import { verifierConformite } from "../src/conformite";
import { messageHl7, ST04, ST05 } from "../src/donnees";

const libelle = (valeur: { readonly code: string; readonly libelle: string }) => `${valeur.code} — ${valeur.libelle}`;

/** Catalogues fixes des agents et des motifs de fin, identiques pour toutes les largeurs. */
async function cataloguesFixes(request: APIRequestContext): Promise<void> {
  const agents = await catalogueFixe(request, ST05.tenant, ST05.catalogues.agents.code, ST05.catalogues.agents.libelle);
  await valeurDuCatalogue({ api: request, tenant: ST05.tenant, catalogue: agents }, ST05.agent);
  const motifs = await catalogueFixe(request, ST05.tenant, ST05.catalogues.motifsFin.code, ST05.catalogues.motifsFin.libelle);
  await valeurDuCatalogue({ api: request, tenant: ST05.tenant, catalogue: motifs }, ST05.motifFin);
}

/** Désignation dans l'interface (idempotente : la même pour tous les tirs). */
async function designer(page: Page): Promise<void> {
  await page.goto("/administration/alertes");
  await page.getByRole("button", { name: "Modifier les paramètres" }).click();
  const parametres = page.getByRole("dialog");
  await parametres.getByLabel("Catalogue des agents (BMR)").selectOption({ label: libelle(ST05.catalogues.agents) });
  await parametres.getByLabel("Catalogue des motifs de fin de portage").selectOption({ label: libelle(ST05.catalogues.motifsFin) });
  await verifierConformite(page);
  await parametres.getByRole("button", { name: "Enregistrer les paramètres" }).click();
  await expect(page.getByRole("dialog")).toBeHidden();
}

test.describe("ST-05 — porteurs de BMR et alertes", () => {
  test("un portage déclaré dans la fiche déclenche une seule alerte au transfert rejoué, accusée dans la file (CA-1, CA-3, CA-5)",
    async ({ page, request }) => {
      // Parcours long (préparation, désignation, modale, ADT, file, contrôles axe-core) : délai triplé.
      test.slow();

      // Arrange
      await cataloguesFixes(request);
      await designer(page);
      const connecteur = ST05.connecteur.code;
      await installationFixe(request, ST05.tenant, { ...ST05.installation, unites: [ST04.unites.urgence, ST04.unites.medecine],
        connecteur: { code: connecteur, nom: ST04.connecteur.nom, systemeSource: ST04.connecteur.systemeSource,
          typeDossier: ST04.connecteur.typeDossier, typeProvincial: ST04.connecteur.typeProvincial } });
      const champs = { dossier: valeurUnique(ST04.patient.gabaritDossier), nam: valeurUnique(ST04.patient.gabaritNam),
        nom: nomUnique(ST04.patient.nom), prenom: ST04.patient.prenom, naissance: ST04.patient.naissance,
        visite: valeurUnique(ST04.visite.gabaritNumero) };
      await envoyerHl7(request, ST05.tenant, connecteur, messageHl7(ST04.admission, { ...champs, controle: valeurUnique("ST05-######"),
        unite: ST04.unites.urgence.code, moment: ST04.moments.admissionHull }));
      const patient = await patientDuDossier(request, ST05.tenant, champs.dossier) ?? "";
      await page.goto(`/patients/${patient}`);
      await page.getByRole("button", { name: "Déclarer un portage" }).click();
      const declaration = page.getByRole("dialog");
      await declaration.getByLabel("Agent").selectOption({ label: libelle(ST05.agent) });
      await declaration.getByLabel("Date de début").fill(ST05.portage.debut);
      await verifierConformite(page);
      await declaration.getByRole("button", { name: "Enregistrer le portage" }).click();
      await expect(page.getByRole("dialog")).toBeHidden();
      const transfert = { ...champs, unite: ST04.unites.medecine.code, moment: ST04.moments.transfert };
      await envoyerHl7(request, ST05.tenant, connecteur, messageHl7(ST04.transfert, { ...transfert, controle: valeurUnique("ST05-######") }));
      await envoyerHl7(request, ST05.tenant, connecteur, messageHl7(ST04.transfert, { ...transfert, controle: valeurUnique("ST05-######") }));
      await page.goto("/alertes");
      const ligneDuPatient = () => page.getByRole("row").filter({ has: page.locator(`a[href="/patients/${patient}"]`) });
      const ligne = ligneDuPatient();
      await expect(ligne).toHaveCount(1);
      await verifierConformite(page);

      // Act
      await ligne.getByRole("button", { name: new RegExp(`^Accuser l'alerte ${ST05.agent.code} — `) }).click();

      // Assert
      await expect(ligneDuPatient()).toHaveCount(0);
      await page.getByRole("checkbox", { name: "Afficher aussi les alertes accusées" }).check();
      await expect(ligneDuPatient().getByText(ST05.attendus.historique)).toBeVisible();
      await verifierConformite(page);
    });
});
