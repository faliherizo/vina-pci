// Catalogue de travail, exigences prouvées ici : EF-015 (matrice e2e/donnees/exigences-catalogue.json).
import { expect, test } from "../src/session";
import { scriptCollisions } from "../src/collisions";
import { MESURE_COLLISIONS } from "../src/donnees";

/** ST-61 : la mesure de `verifierConformite` signale ce qui est collé et laisse passer ce qui est espacé (sans quoi tout resterait vert). */
for (const cas of MESURE_COLLISIONS.cas) {
  test(`mesure des collisions : ${cas.nom}`, async ({ page }) => {
    // Arrange
    await page.setContent(cas.html);

    // Act
    const constats = await page.evaluate<readonly string[]>(scriptCollisions(MESURE_COLLISIONS.ecart));

    // Assert
    expect(constats).toEqual(cas.constats);
  });
}
