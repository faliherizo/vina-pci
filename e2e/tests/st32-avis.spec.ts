import { expect, test, type Page } from "../src/session";
import { creerConnecteur, creerInstallation, creerUnite, envoyerHl7, nomUnique, valeurUnique } from "../src/api";
import { verifierConformite } from "../src/conformite";
import { messageHl7, MT08, ST01 } from "../src/donnees";

const TYPE = "Message d'interface en exception";

/** Réponse d'une écriture sur les avis (marquage lu) ; une lecture GET n'en est pas une. */
function marquage(page: Page) {
  return page.waitForResponse((reponse) => reponse.url().includes("/avis") && reponse.request().method() !== "GET");
}

/**
 * ST-32 (UI-82) : un message HL7 mis en exception produit un avis non lu ; le marquer lu, un à un ou en bloc, réussit et laisse la page
 * conforme dans chaque état. Les avis sont partagés par le tenant : seules les réponses du serveur et la conformité sont vérifiées.
 */
test.describe("ST-32 — avis dans l'application", () => {
  test("un avis non lu se marque lu, puis tous en bloc, la page restant conforme", async ({ page, request }) => {
    // Arrange
    const code = valeurUnique(ST01.connecteur.gabaritCode);
    const installation = await creerInstallation(request, MT08.tenant, valeurUnique(ST01.installation.gabaritCode), ST01.installation.nom);
    await creerUnite(request, MT08.tenant, installation, ST01.unite);
    await creerConnecteur(request, MT08.tenant, { code, nom: ST01.connecteur.nom, systemeSource: ST01.connecteur.systemeSource,
      installationId: installation, typeDossier: ST01.connecteur.typeDossier });
    await envoyerHl7(request, MT08.tenant, code, messageHl7(ST01.admission, { controle: valeurUnique("AVI-######"),
      dossier: valeurUnique(ST01.patient.gabaritDossier), visite: valeurUnique(ST01.visite.gabaritNumero), nom: nomUnique(ST01.patient.nom),
      prenom: ST01.patient.prenom, naissance: ST01.patient.naissance, unite: ST01.uniteInconnue }));
    const marquer = page.getByRole("button", { name: `Marquer comme lu : ${TYPE}` }).first();
    await expect(async () => {
      await page.goto("/avis");
      await expect(marquer).toBeVisible();
    }).toPass({ timeout: 45_000 });
    await verifierConformite(page);
    const lectureUnique = marquage(page);
    await marquer.click();
    expect((await lectureUnique).ok()).toBe(true);
    await verifierConformite(page);
    const lectureEnBloc = marquage(page);

    // Act
    await page.getByRole("button", { name: "Tout marquer comme lu" }).click();

    // Assert
    expect((await lectureEnBloc).ok()).toBe(true);
    await verifierConformite(page);
  });
});
