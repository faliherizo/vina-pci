import { expect, test, type APIRequestContext } from "../src/session";
import { envoyerHl7, installationFixe, nomUnique, patientDuDossier, valeurUnique } from "../src/api";
import { verifierConformite } from "../src/conformite";
import { messageHl7, ST38B } from "../src/donnees";

// Critères B de l'annexe 7.00 montrés ici (donnees/exigences-techniques.json) : B.7.15

interface Dossier { readonly id: string; readonly dossier: string; readonly visite: string }

const PATIENT = { nom: nomUnique(ST38B.patient.nom), prenom: ST38B.patient.prenom, naissance: ST38B.patient.naissance };

/** Admet un dossier par l'ADT (A01) et renvoie son identifiant, son numéro de dossier et sa visite (Arrange). */
async function admettre(request: APIRequestContext, champs: { readonly nam: string; readonly moment: string }): Promise<Dossier> {
  const dossier = valeurUnique(ST38B.patient.gabaritDossier);
  const visite = valeurUnique(ST38B.visite.gabaritNumero);
  await envoyerHl7(request, ST38B.tenant, ST38B.connecteur.code, messageHl7(ST38B.admission, { ...PATIENT, ...champs, dossier, visite,
    unite: ST38B.unite.code, controle: valeurUnique("ST38B-######") }));
  const id = await patientDuDossier(request, ST38B.tenant, dossier);
  if (id === undefined) throw new Error("Dossier admis introuvable");
  return { id, dossier, visite };
}

/** Deux dossiers de la même personne, admis séparément puis réunis par une fusion A40 du système source. */
async function fusionner(request: APIRequestContext): Promise<{ survivant: Dossier; absorbe: Dossier }> {
  await installationFixe(request, ST38B.tenant, { ...ST38B.installation, unites: [ST38B.unite],
    connecteur: { ...ST38B.connecteur } });
  const nam = valeurUnique(ST38B.patient.gabaritNam);
  const absorbe = await admettre(request, { nam: valeurUnique(ST38B.patient.gabaritNam), moment: ST38B.moments.admissionAbsorbe });
  const survivant = await admettre(request, { nam, moment: ST38B.moments.admissionSurvivant });
  const reponse = await envoyerHl7(request, ST38B.tenant, ST38B.connecteur.code, messageHl7(ST38B.fusion, { ...PATIENT, nam,
    dossier: survivant.dossier, dossierAbsorbe: absorbe.dossier, moment: ST38B.moments.fusion, controle: valeurUnique("ST38B-######") }));
  expect(reponse.ok()).toBe(true);
  return { survivant, absorbe };
}

const sejour = (visite: string) => `${ST38B.installation.code} — ${ST38B.installation.nom} · visite ${visite}`;

test.describe("ST-38 b — vue consolidée de la fiche du dossier survivant", () => {
  test("la fiche du survivant présente le séjour du dossier absorbé avec la mention de son dossier d'origine (CA-1, R-12)",
    async ({ page, request }) => {
      // Arrange
      const { survivant, absorbe } = await fusionner(request);
      const reference = absorbe.id.slice(0, 8).toUpperCase();

      // Act
      await page.goto(`/patients/${survivant.id}`);

      // Assert
      const venu = page.getByRole("article", { name: sejour(absorbe.visite) });
      await expect(venu.getByText(`Dossier d'origine : ${reference} (dossier absorbé).`)).toBeVisible();
      await expect(venu.getByRole("link", { name: `Ouvrir le dossier d'origine ${reference}` }))
        .toHaveAttribute("href", `/patients/${absorbe.id}`);
      await expect(page.getByRole("article", { name: sejour(survivant.visite) }).getByRole("link")).toHaveCount(0);
      await verifierConformite(page);
    });

  test("la fiche du dossier absorbé renvoie au survivant et ne montre que ses propres données (CA-2, R-10)", async ({ page, request }) => {
    // Arrange
    const { survivant, absorbe } = await fusionner(request);

    // Act
    await page.goto(`/patients/${absorbe.id}`);

    // Assert
    await expect(page.getByText(ST38B.attendus.bandeauAbsorbe)).toBeVisible();
    await expect(page.getByRole("article", { name: sejour(absorbe.visite) })).toBeVisible();
    await expect(page.getByRole("article", { name: sejour(survivant.visite) })).toHaveCount(0);
    await expect(page.getByRole("link", { name: /Ouvrir le dossier d'origine/ })).toHaveCount(0);
    await verifierConformite(page);
  });

  test("défaire la fusion : modale conforme, motif exigé, défusion consignée sur la fiche (ST-38, R-6)", async ({ page, request }) => {
    // Arrange
    const { survivant } = await fusionner(request);
    await page.goto(`/patients/${survivant.id}`);
    await page.getByRole("button", { name: "Défaire la fusion", exact: true }).click();
    const modale = page.getByRole("dialog", { name: "Défaire la fusion de dossiers" });
    await verifierConformite(page);
    await modale.getByRole("button", { name: "Défaire la fusion", exact: true }).click();
    await expect(modale.getByLabel("Motif de la défusion")).toHaveAttribute("aria-invalid", "true");
    await verifierConformite(page);
    await modale.getByLabel("Motif de la défusion").fill(ST38B.defusion.motif);

    // Act
    await modale.getByRole("button", { name: "Défaire la fusion", exact: true }).click();

    // Assert
    await expect(modale).toBeHidden();
    await expect(page.getByText(ST38B.defusion.mentionDefaite)).toContainText(ST38B.defusion.motif);
    await verifierConformite(page);
  });
});
