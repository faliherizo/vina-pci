import { expect, test, type APIRequestContext } from "../src/session";
import { ADRESSE_API, jetonOperateur, valeurUnique } from "../src/api";
import { verifierConformite } from "../src/conformite";
import { ST41 } from "../src/donnees";

// Critères B de l'annexe 7.00 montrés ici (donnees/exigences-techniques.json) : B.13.8

const ARRETS = `${ADRESSE_API}/api/v1/plateforme/arrets`;
const HEURE = 60 * 60 * 1000;
const operateur = () => jetonOperateur(ST41.operateur.sujet, ST41.operateur.permissions);

/** Publie par l'API (Arrange) un avis visant le tenant de démonstration, dans le nombre de jours donné ; rend son message. */
async function publierAvis(request: APIRequestContext, jours: number): Promise<string> {
  const messageFr = valeurUnique(ST41.avis.gabaritMessage);
  const debut = new Date(Date.now() + jours * 24 * HEURE);
  const fin = new Date(debut.getTime() + ST41.avis.dureeHeures * HEURE);
  const reponse = await request.post(ARRETS, { headers: { Authorization: `Bearer ${operateur()}` }, data: { debut: debut.toISOString(),
    fin: fin.toISOString(), messageFr, messageEn: ST41.avis.messageEn, tousLesLocataires: false, locataires: [ST41.tenant] } });
  expect(reponse.status()).toBe(201);
  return messageFr;
}

test.describe("ST-41 — bandeau d'arrêt planifié", () => {
  test("l'utilisateur du tenant visé voit le bandeau dès la publication de l'avis (R-5, R-8)", async ({ page, request }) => {
    // Arrange
    const message = await publierAvis(request, ST41.delais.annonceJours);

    // Act
    await page.goto("/");

    // Assert
    await expect(page.getByRole("region", { name: ST41.attendus.bandeau })).toContainText(message);
    await verifierConformite(page);
  });

  test("la console refuse un avis publié moins de 24 heures avant l'arrêt (R-1)", async ({ page }) => {
    // Arrange
    await page.addInitScript((jeton) => { sessionStorage.setItem("pci.jeton-developpement", jeton); }, operateur());
    await page.goto("/plateforme/arrets");
    await page.getByRole("button", { name: "Publier un avis d'arrêt" }).click();
    const modale = page.getByRole("dialog");
    await modale.getByLabel("Début de l'arrêt").fill(ST41.delais.preavisInsuffisant);
    await modale.getByLabel("Fin de l'arrêt").fill(ST41.delais.finPreavisInsuffisant);
    await modale.getByLabel("Message en français").fill(valeurUnique(ST41.avis.gabaritMessage));
    await modale.getByLabel("Message en anglais").fill(ST41.avis.messageEn);

    // Act
    await modale.getByRole("button", { name: "Publier l'avis" }).click();

    // Assert
    await expect(modale.getByText(ST41.attendus.preavis)).toBeVisible();
    await verifierConformite(page);
  });

  test("l'opérateur retire un avis après confirmation (R-6)", async ({ page, request }) => {
    // Arrange
    const message = await publierAvis(request, ST41.delais.retraitJours);
    await page.addInitScript((jeton) => { sessionStorage.setItem("pci.jeton-developpement", jeton); }, operateur());
    await page.goto("/plateforme/arrets");
    const ligne = page.getByRole("row", { name: new RegExp(message) });
    await ligne.getByRole("button", { name: /^Retirer l'avis de l'arrêt du / }).click();
    await verifierConformite(page);

    // Act
    await page.getByRole("dialog").getByRole("button", { name: "Retirer l'avis" }).click();

    // Assert
    await expect(ligne).toContainText(ST41.attendus.retire);
    await verifierConformite(page);
  });
});
