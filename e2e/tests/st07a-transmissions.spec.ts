// Annexe 7.00, critères prouvés ici : A.3.2, A.4.3 (matrice e2e/donnees/exigences-fonctionnelles.json).
// Catalogue de travail, exigences prouvées ici : EF-010 (matrice e2e/donnees/exigences-catalogue.json).
import { expect, test } from "../src/session";
import { casDeclaresDuPatient, creerPatientAuNam, deciderCas, declarerCas, installationFixe, nomUnique, valeurUnique } from "../src/api";
import { libelleValeur } from "../src/aides";
import { verifierConformite } from "../src/conformite";
import { ST02, ST07A } from "../src/donnees";
import { preparerWorkflow, transmissionsDuCas } from "../src/transmissions";

// Critères B de l'annexe 7.00 montrés ici (donnees/exigences-techniques.json) : B.7.3

test.describe("ST-07 a — transmissions vers SI-SPIN", () => {
  test("le déclencheur désigné dans l'interface prépare une transmission en attente à la décision d'un cas (règle 1, CA-1, CA-2 bis ; "
    + "ST-28 CA-5)",
    async ({ page, request }) => {
      // Arrange
      const workflow = await preparerWorkflow(request, ST07A.tenant);
      await page.goto("/administration/transmissions");
      await page.getByLabel("État déclencheur").selectOption({ label: libelleValeur(ST02.etats.confirme) });
      await page.getByRole("checkbox", { name: libelleValeur(ST02.programme) }).check();
      await page.getByRole("checkbox", { name: ST07A.attendus.caseAdmission }).check();
      await verifierConformite(page);
      await page.getByRole("button", { name: "Enregistrer le déclencheur" }).click();
      await expect(page.getByRole("status").filter({ hasText: ST07A.attendus.enregistre })).toBeVisible();
      const installation = await installationFixe(request, ST07A.tenant, { ...ST07A.installation, unites: [] });
      const patient = await creerPatientAuNam(request, ST07A.tenant, { nom: nomUnique(ST07A.patient.nom), prenom: ST07A.patient.prenom,
        dateNaissance: ST07A.patient.dateNaissance, nam: valeurUnique(ST07A.patient.gabaritNam) });
      const cas = await declarerCas(request, ST07A.tenant, { patientId: patient, programmeId: workflow.programme, installationId: installation,
        debut: ST07A.debut });
      const [declare] = await casDeclaresDuPatient(request, ST07A.tenant, patient);

      // Act
      const decision = await deciderCas(request, ST07A.tenant, cas, { version: declare?.version, etatId: workflow.confirme,
        motifId: workflow.motif });

      // Assert
      expect(decision.status()).toBe(204);
      expect(await transmissionsDuCas(request, ST07A.tenant, cas)).toEqual([expect.objectContaining({ statut: "EN_ATTENTE", destination: "SI_SPIN" })]);
      await page.reload();
      // La file mêle décisions de cas et statuts de porteur (ST-28) préparés en parallèle : la plus récente décision de cas est la nôtre.
      const premiere = page.getByRole("table", { name: ST07A.attendus.tableau }).getByRole("row").filter({ hasText: ST07A.attendus.nature })
        .first();
      await expect(premiere.getByRole("cell", { name: ST07A.attendus.statut, exact: true })).toBeVisible();
      await expect(premiere.getByRole("cell", { name: ST07A.attendus.destination })).toBeVisible();
      await expect(premiere.getByRole("cell", { name: ST07A.attendus.nature })).toBeVisible();
      await expect(page.getByRole("checkbox", { name: ST07A.attendus.caseAdmission })).toBeChecked();
      await expect(page.getByLabel("État déclencheur")).toHaveValue(workflow.confirme);
      await verifierConformite(page);
    });
});
