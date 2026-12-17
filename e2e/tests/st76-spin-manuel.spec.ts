// Addenda 05, réponses E-115 et E-117 : saisie manuelle dans SI-SPIN si l'interface n'est pas en service (ST-76).
import { CLE_JETON, expect, test } from "../src/session";
import { ADRESSE_API, casDeclaresDuPatient, configurerType, creerPatientAuNam, deciderCas, declarerCas, installationFixe, jeton, nomUnique,
  valeurUnique } from "../src/api";
import { verifierConformite } from "../src/conformite";
import { ST76 } from "../src/donnees";
import { preparerWorkflow, transmissionsDuCas, type Workflow } from "../src/transmissions";
import type { APIRequestContext, Page } from "../src/session";

// Critères B de l'annexe 7.00 montrés ici (donnees/exigences-techniques.json) : B.7.3

/**
 * Désignation identique dans les deux essais (les largeurs s'exécutent en parallèle sur le même tenant) : état confirmé, programme de
 * ST-02, déclarations saisies à la main.
 */
async function designerModeManuel(request: APIRequestContext): Promise<Workflow> {
  await configurerType(request, ST76.tenant, ST76.typeNam);
  const workflow = await preparerWorkflow(request, ST76.tenant);
  const reponse = await request.post(`${ADRESSE_API}/api/v1/transmissions/designation`, { headers: { Authorization: `Bearer ${jeton(ST76.tenant)}` },
    data: { etatDeclencheur: workflow.confirme, programmes: [workflow.programme], declarationsManuelles: true } });
  expect(reponse.status()).toBe(204);
  return workflow;
}

/** Session de l'administratrice de démonstration dans le tenant voisin. */
async function ouvrirSessionVoisine(page: Page): Promise<void> {
  await page.addInitScript(([cle, valeur]) => { sessionStorage.setItem(cle, valeur); }, [CLE_JETON, jeton(ST76.tenant)] as const);
}

test.describe("ST-76 — déclarations SI-SPIN saisies à la main", () => {
  test("une déclaration du mode manuel est à saisir, puis marquée saisie après confirmation (CA-2 à CA-4, CA-6)",
    async ({ page, request }) => {
      test.setTimeout(ST76.attenteDistributionMs + 60_000);
      // Arrange
      const workflow = await designerModeManuel(request);
      const installation = await installationFixe(request, ST76.tenant, { ...ST76.installation, unites: [] });
      const patient = await creerPatientAuNam(request, ST76.tenant, { nom: nomUnique(ST76.patient.nom), prenom: ST76.patient.prenom,
        dateNaissance: ST76.patient.dateNaissance, nam: valeurUnique(ST76.patient.gabaritNam) });
      const cas = await declarerCas(request, ST76.tenant, { patientId: patient, programmeId: workflow.programme, installationId: installation,
        debut: ST76.debut });
      const [declare] = await casDeclaresDuPatient(request, ST76.tenant, patient);
      expect((await deciderCas(request, ST76.tenant, cas, { version: declare?.version, etatId: workflow.confirme,
        motifId: workflow.motif })).status()).toBe(204);
      await expect.poll(async () => (await transmissionsDuCas(request, ST76.tenant, cas)).map((transmission) => transmission.statut),
        { timeout: ST76.attenteDistributionMs, intervals: [5_000] }).toEqual(["A_SAISIR"]);
      await ouvrirSessionVoisine(page);
      await page.goto(ST76.attendus.page);
      const rangee = page.getByRole("table", { name: ST76.attendus.tableau }).getByRole("row")
        .filter({ has: page.locator(`a[href="/patients/${patient}"]`) });
      await expect(rangee).toHaveCount(1);
      await verifierConformite(page);
      await rangee.getByRole("button", { name: ST76.attendus.marquer }).click();
      const modale = page.getByRole("dialog", { name: ST76.attendus.modale });
      await expect(modale).toBeVisible();
      await verifierConformite(page);

      // Act
      await modale.getByRole("button", { name: ST76.attendus.marquer }).click();

      // Assert
      await expect(modale).toBeHidden();
      await expect(rangee).toHaveCount(0);
      expect(await transmissionsDuCas(request, ST76.tenant, cas)).toEqual([expect.objectContaining({ statut: "SAISIE_MANUELLE" })]);
      await verifierConformite(page);
    });

  test("la désignation montre le mode manuel coché (CA-1, CA-6)", async ({ page, request }) => {
    // Arrange
    await designerModeManuel(request);
    await ouvrirSessionVoisine(page);

    // Act
    await page.goto("/administration/transmissions");

    // Assert
    await expect(page.getByRole("checkbox", { name: ST76.attendus.caseManuelle })).toBeChecked();
    await verifierConformite(page);
  });
});
