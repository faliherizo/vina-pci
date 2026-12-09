// Annexe 7.00, critères prouvés ici : A.2.1 (matrice e2e/donnees/exigences-fonctionnelles.json).
// Catalogue de travail, exigences prouvées ici : EF-021 (matrice e2e/donnees/exigences-catalogue.json).
import { expect, test, type APIRequestContext } from "../src/session";
import {
  ADRESSE_API, catalogueFixe, envoyerHl7, installationFixe, jeton, nomUnique, patientDuDossier, valeurDuCatalogue, valeurUnique,
} from "../src/api";
import { verifierConformite } from "../src/conformite";
import { messageHl7, ST04, ST05, ST17 } from "../src/donnees";

const libelle = (valeur: { readonly code: string; readonly libelle: string }) => `${valeur.code} — ${valeur.libelle}`;

/** Catalogues et désignation de ST-05 (mêmes codes) : l'état du tenant est le même quel que soit l'ordre des spécifications. */
async function designerLesAgents(request: APIRequestContext): Promise<void> {
  const agents = await catalogueFixe(request, ST17.tenant, ST05.catalogues.agents.code, ST05.catalogues.agents.libelle);
  await valeurDuCatalogue({ api: request, tenant: ST17.tenant, catalogue: agents }, ST05.agent);
  const motifs = await catalogueFixe(request, ST17.tenant, ST05.catalogues.motifsFin.code, ST05.catalogues.motifsFin.libelle);
  await valeurDuCatalogue({ api: request, tenant: ST17.tenant, catalogue: motifs }, ST05.motifFin);
  const reponse = await request.post(`${ADRESSE_API}/api/v1/alertes/parametres`, { headers: { Authorization: `Bearer ${jeton(ST17.tenant)}` },
    data: { catalogueAgentsId: agents, catalogueMotifsFinId: motifs } });
  expect(reponse.status()).toBe(204);
}

/** Admet un patient unique dans l'urgence de l'installation des contacts ; rend ses champs HL7 et son identifiant. */
async function admettre(request: APIRequestContext, moment: string) {
  const champs = { dossier: valeurUnique(ST04.patient.gabaritDossier), nam: valeurUnique(ST04.patient.gabaritNam),
    nom: nomUnique(ST04.patient.nom), prenom: ST04.patient.prenom, naissance: ST04.patient.naissance,
    visite: valeurUnique(ST04.visite.gabaritNumero), unite: ST04.unites.urgence.code };
  await envoyerHl7(request, ST17.tenant, ST17.connecteur.code, messageHl7(ST04.admission, { ...champs, controle: valeurUnique("ST17-######"),
    moment }));
  return { champs, id: await patientDuDossier(request, ST17.tenant, champs.dossier) ?? "" };
}

test.describe("ST-17 — recherche des contacts et acquisition des cas", () => {
  test("le contact présent dans la même unité est trouvé, mis sous suivi, puis alerté à son transfert (CA-1 à CA-3)",
    async ({ page, request }) => {
      // Parcours long (préparation, recherche, modale, ADT, file, contrôles axe-core) : délai triplé.
      test.slow();

      // Arrange
      await designerLesAgents(request);
      await installationFixe(request, ST17.tenant, { ...ST17.installation, unites: [ST04.unites.urgence, ST04.unites.medecine],
        connecteur: { code: ST17.connecteur.code, nom: ST04.connecteur.nom, systemeSource: ST04.connecteur.systemeSource,
          typeDossier: ST04.connecteur.typeDossier, typeProvincial: ST04.connecteur.typeProvincial } });
      const index = await admettre(request, ST17.moments.admissionIndex);
      const contact = await admettre(request, ST17.moments.admissionContact);
      await page.goto(`/patients/${index.id}`);
      await page.getByRole("link", { name: "Rechercher les contacts" }).click();
      await page.getByLabel("Début de la période").fill(ST17.periode.debut);
      await page.getByLabel("Fin de la période (incluse)").fill(ST17.periode.fin);
      await page.getByRole("button", { name: "Rechercher les contacts" }).click();
      const ligne = page.getByRole("row").filter({ has: page.locator(`a[href="/patients/${contact.id}"]`) });
      await expect(ligne).toHaveCount(1);
      await verifierConformite(page);
      await ligne.getByRole("checkbox").check();
      await page.getByRole("button", { name: "Mettre 1 contact sous suivi" }).click();
      const suivi = page.getByRole("dialog");
      await suivi.getByLabel("Agent").selectOption({ label: libelle(ST05.agent) });
      await suivi.getByLabel("Date de début").fill(ST17.suivi.debut);
      await verifierConformite(page);

      // Act
      await suivi.getByRole("button", { name: "Confirmer la mise sous suivi" }).click();

      // Assert
      await expect(page.getByText(ST17.attendus.suivisCrees)).toBeVisible();
      await expect(ligne.getByRole("cell", { name: ST17.attendus.sousSuivi, exact: true })).toBeVisible();
      await verifierConformite(page);
      await envoyerHl7(request, ST17.tenant, ST17.connecteur.code, messageHl7(ST04.transfert, { ...contact.champs,
        unite: ST04.unites.medecine.code, moment: ST17.moments.transfertContact, controle: valeurUnique("ST17-######") }));
      await page.goto("/alertes");
      await expect(page.getByRole("row").filter({ has: page.locator(`a[href="/patients/${contact.id}"]`) })).toHaveCount(1);
    });

  test("le seuil d'acquisition se fixe dans les définitions et le registre se filtre par acquisition (CA-4)", async ({ page }) => {
    // Arrange
    await page.goto("/administration/surveillance");
    await page.getByRole("button", { name: "Modifier le seuil" }).click();
    const modale = page.getByRole("dialog");
    await modale.getByLabel("Seuil d'acquisition nosocomiale (heures après l'admission)").fill(ST17.seuilHeures);
    await verifierConformite(page);

    // Act
    await modale.getByRole("button", { name: "Enregistrer le seuil" }).click();

    // Assert
    await expect(page.getByText(ST17.attendus.seuil)).toBeVisible();
    await page.goto("/surveillance/cas");
    await page.getByLabel("Filtrer par acquisition").selectOption("NOSOCOMIALE");
    await expect(page.getByLabel("Filtrer par acquisition")).toHaveValue("NOSOCOMIALE");
    await verifierConformite(page);
  });
});
