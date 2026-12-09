// Catalogue de travail, exigences prouvées ici : EFT-007, EFT-001 (matrice e2e/donnees/exigences-catalogue.json).
import { expect, test, type APIRequestContext, type Page } from "../src/session";
import { creerConnecteur, envoyerHl7, installationFixe, jeton, nomUnique, sejoursDuDossier, valeurUnique } from "../src/api";
import { verifierConformite } from "../src/conformite";
import { filtrerListe } from "../src/listes";
import { EFT007, messageHl7, ST01 } from "../src/donnees";

/** Connecteur du tenant de démonstration, sur son installation fixe ; rend son code. */
async function connecteurDeLaDemonstration(request: APIRequestContext): Promise<string> {
  const installation = await installationFixe(request, EFT007.tenant, { ...EFT007.installation, unites: [ST01.unite] });
  const code = valeurUnique(EFT007.connecteur.gabaritCode);
  await creerConnecteur(request, EFT007.tenant, { code, nom: EFT007.connecteur.nom, systemeSource: EFT007.connecteur.systemeSource,
    installationId: installation, typeDossier: EFT007.connecteur.typeDossier });
  return code;
}

/** Session de l'organisation voisine dans l'onglet : même sujet, autre tenant (EFT-006). */
async function sessionVoisine(page: Page): Promise<void> {
  await page.addInitScript(([cle, valeur]) => { sessionStorage.setItem(cle, valeur); },
    ["pci.jeton-developpement", jeton(EFT007.voisin)] as const);
}

/**
 * EFT-007 — le contexte du tenant suit les connecteurs : un message HL7 adressé au connecteur d'un autre tenant ne trouve rien et
 * n'écrit rien, et l'écran Intégration de l'organisation voisine ne le montre pas. Les traitements asynchrones (MLLP, lots, reprises,
 * exports, extractions, avis) sont prouvés par leurs tests d'intégration sur PostgreSQL (« autre tenant »).
 */
test.describe("EFT-007 — contexte du tenant préservé par les connecteurs", () => {
  test("un message adressé au connecteur d'un autre tenant est refusé sans rien enregistrer", async ({ request }) => {
    // Arrange
    const code = await connecteurDeLaDemonstration(request);
    const dossier = valeurUnique(EFT007.patient.gabaritDossier);
    const admission = messageHl7(ST01.admission, { controle: valeurUnique("T7-######"), dossier, nom: nomUnique(EFT007.patient.nom),
      prenom: EFT007.patient.prenom, naissance: EFT007.patient.naissance, unite: ST01.unite.code,
      visite: valeurUnique(EFT007.visite.gabaritNumero) });

    // Act
    const reponse = await envoyerHl7(request, EFT007.voisin, code, admission);

    // Assert
    expect(reponse.status()).toBe(404);
    expect(await reponse.json()).toMatchObject({ code: EFT007.attendus.introuvable });
    expect(await sejoursDuDossier(request, EFT007.tenant, dossier)).toEqual([]);
    expect(await sejoursDuDossier(request, EFT007.voisin, dossier)).toEqual([]);
  });

  test("l'écran Intégration de l'organisation voisine ne montre pas le connecteur de la démonstration", async ({ page, request }) => {
    // Arrange
    const code = await connecteurDeLaDemonstration(request);
    await sessionVoisine(page);

    // Act
    await page.goto("/administration/integration");

    // Assert
    await expect(page.getByRole("heading", { level: 1, name: EFT007.attendus.ecran })).toBeVisible();
    await filtrerListe(page, code);
    await expect(page.getByRole("cell", { name: `${code} — ${EFT007.connecteur.nom}` })).toHaveCount(0);
    await verifierConformite(page);
  });
});
