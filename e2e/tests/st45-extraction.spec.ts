import { expect, test } from "../src/session";
import { valeurUnique } from "../src/api";
import { verifierConformite } from "../src/conformite";
import { ST45 } from "../src/donnees";

/**
 * ST-45 (B.2.5 ; ADR 0049) — clé d'extraction pour Excel et Power BI : émise dans la page et montrée une fois, elle ouvre le flux des
 * cas dé-identifié (en-tête Bearer, comme Power Query) et rien d'autre ; révoquée, elle est refusée. Scénarios :
 * e2e/scenarios/st45-extraction.md.
 */
test.describe("ST-45 — clés d'extraction", () => {
  test("une clé émise ouvre le flux des cas, aucune autre route, et cesse d'ouvrir après révocation", async ({ page, request }) => {
    // Émission, lecture du flux, révocation et trois contrôles axe-core : délai triplé.
    test.slow();

    // Arrange
    const libelle = valeurUnique(ST45.cle.gabaritLibelle);
    await page.goto("/analytique/extraction");
    await page.getByRole("button", { name: "Émettre une clé" }).click();
    const modale = page.getByRole("dialog", { name: "Émettre une clé d'extraction" });
    await modale.getByLabel("Libellé de la clé").fill(libelle);
    await modale.getByLabel(/Durée de validité/).fill(ST45.cle.joursValidite);
    await verifierConformite(page);
    await modale.getByRole("button", { name: "Émettre la clé" }).click();
    const cle = await modale.getByLabel("Clé d'extraction").inputValue();
    await expect(modale.getByLabel(/Requête Power Query/)).toHaveValue(new RegExp(`Bearer ${cle.replace(/[.]/g, "\\.")}`));
    await verifierConformite(page);
    await modale.getByRole("button", { name: "Fermer" }).click();
    const parametres = { programmeId: ST45.flux.programmeId, debut: ST45.flux.debut, fin: ST45.flux.fin };
    const entetes = { Authorization: `Bearer ${cle}` };

    // Act
    const flux = await request.get(ST45.flux.chemin, { params: parametres, headers: entetes });

    // Assert
    expect(flux.status()).toBe(200);
    expect(flux.headers()["content-type"]).toContain("text/csv");
    expect((await request.get(ST45.flux.routeFermee, { headers: entetes })).status()).toBe(403);
    await page.reload();
    const ligne = page.getByRole("row").filter({ has: page.getByRole("rowheader", { name: libelle }) });
    await expect(ligne.getByRole("cell", { name: "Active" })).toBeVisible();
    await expect(ligne.getByRole("cell", { name: "Jamais" })).toHaveCount(0);
    await ligne.getByRole("button", { name: `Révoquer : ${libelle}` }).click();
    await page.getByRole("dialog", { name: "Révoquer la clé d'extraction" }).getByRole("button", { name: "Confirmer la révocation" }).click();
    await expect(ligne.getByRole("cell", { name: "Révoquée" })).toBeVisible();
    await verifierConformite(page);
    expect((await request.get(ST45.flux.chemin, { params: parametres, headers: entetes })).status()).toBe(401);
  });
});
