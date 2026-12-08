import { expect, test, type APIRequestContext } from "../src/session";
import { creerIndicateur, creerPatientAuNam, declarerCas, nomUnique, valeurUnique } from "../src/api";
import { joursAvant } from "../src/aides";
import { verifierConformite } from "../src/conformite";
import { A51, EF007 } from "../src/donnees";
import { admettreEtTransmettre, definitionDuProgramme, installationDesProgrammes, referencesDuProgramme } from "../src/surveillance";

/**
 * Un cas détecté sur le résultat de l'organisme du programme (définition fixe de la largeur) et un cas déclaré sans résultat, dans
 * l'installation des programmes ; rend le code d'un indicateur unique du programme, rapporté aux patients-jours.
 */
async function deuxCasEtIndicateur(request: APIRequestContext, largeur: string): Promise<string> {
  await definitionDuProgramme(request, EF007.programme, `${EF007.programme.cle}-${largeur}`);
  await admettreEtTransmettre(request, EF007.programme, EF007.programme.observation.valeur);
  const installationId = await installationDesProgrammes(request);
  const { programmeId } = await referencesDuProgramme(request, EF007.programme);
  const patientId = await creerPatientAuNam(request, EF007.tenant, { nom: nomUnique(EF007.patientDeclare.nom),
    prenom: EF007.patientDeclare.prenom, dateNaissance: EF007.patientDeclare.dateNaissance, nam: valeurUnique(EF007.patientDeclare.gabaritNam) });
  await declarerCas(request, EF007.tenant, { patientId, programmeId, installationId,
    debut: joursAvant(EF007.joursDepuisCasDeclare) });
  const code = valeurUnique(EF007.indicateur.gabaritCode);
  await creerIndicateur(request, EF007.tenant, { code, libelles: { "fr-CA": EF007.indicateur.libelle }, formule: {
    programmeId, etats: [], denominateur: "PATIENTS_JOURS", multiplicateur: EF007.indicateur.multiplicateur } });
  return code;
}

/**
 * EF-007, EF-008, A.4.7 (ST-24) — taux d'un indicateur ventilé par pathogène : l'organisme du résultat qui a fait naître le cas, sans
 * exporter les cas ; scénarios : e2e/scenarios/exigences-st62.md.
 */
test.describe("EF-007 — taux ventilé par pathogène", () => {
  test("le cas détecté compte sous son organisme, le cas déclaré sans résultat « non attribué »", async ({ page, request }, infos) => {
    // Parcours long (catalogues, définition, ADT et ORU, cas déclaré, contrôle axe-core) : délai triplé.
    test.slow();

    // Arrange
    const code = await deuxCasEtIndicateur(request, infos.project.name);
    await page.goto("/analytique/rapports");
    const formulaire = page.getByRole("form", { name: "Taux d'un indicateur" });
    await formulaire.getByLabel("Indicateur").selectOption({ label: `${code} — ${EF007.indicateur.libelle}` });
    await formulaire.getByLabel("Installation", { exact: true }).selectOption({ label: `${A51.installation.code} — ${A51.installation.nom}` });
    await formulaire.getByLabel("Premier jour").fill(joursAvant(EF007.joursPeriode));
    await formulaire.getByLabel("Dernier jour").fill(joursAvant(0));
    await formulaire.getByLabel("Ventiler par").selectOption({ label: EF007.axe });

    // Act
    await formulaire.getByRole("button", { name: "Calculer" }).click();

    // Assert
    const tableau = page.getByRole("table", { name: EF007.attendus.tableau });
    await expect(tableau.getByRole("rowheader", { name: EF007.attendus.organisme, exact: true })).toBeVisible();
    await expect(tableau.getByRole("rowheader", { name: EF007.attendus.nonAttribue })).toBeVisible();
    await verifierConformite(page);
  });
});
