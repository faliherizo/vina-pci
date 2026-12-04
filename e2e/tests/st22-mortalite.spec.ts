import { expect, test } from "../src/session";
import {
  catalogueFixe, creerPatient, declarerCas, declarerDeces, designerProgrammes, envoyerHl7, installationFixe, nomUnique, valeurDuCatalogue, valeurUnique,
} from "../src/api";
import { verifierConformite } from "../src/conformite";
import { messageHl7, ST02, ST03, ST22 } from "../src/donnees";

/**
 * ST-22 (A.4.6, A.4.8 ; ADR 0034) — décès déclaré dans la fiche du patient, rapport de mortalité filtré par installation avec cause,
 * imputabilité et diagnostic des 30 jours ; scénarios : e2e/scenarios/st22-mortalite.md.
 */
test.describe("ST-22 — décès et rapport de mortalité", () => {
  test("un décès déclaré dans la fiche s'affiche et ne peut plus être déclaré une seconde fois", async ({ page, request }) => {
    // Fiche du patient et deux contrôles axe-core : délai triplé, comme les autres parcours de la fiche.
    test.slow();

    // Arrange
    await installationFixe(request, ST22.tenant, { ...ST22.installation, unites: [] });
    const patient = await creerPatient(request, ST22.tenant, ST22.patient);
    const cause = valeurUnique(ST22.deces.gabaritCause);
    await page.goto(`/patients/${patient.id}`);
    const section = page.getByRole("region", { name: "Décès" });
    await section.getByRole("button", { name: "Déclarer le décès" }).click();
    const modale = page.getByRole("dialog", { name: "Déclarer le décès" });
    await modale.getByLabel("Installation").selectOption({ label: `${ST22.installation.code} — ${ST22.installation.nom}` });
    await modale.getByLabel("Date du décès").fill(ST22.deces.date);
    await modale.getByLabel("Cause du décès").fill(cause);
    await modale.getByLabel("Imputabilité").selectOption({ label: ST22.deces.libelleImputabilite });
    await verifierConformite(page);

    // Act
    await modale.getByRole("button", { name: "Enregistrer le décès" }).click();

    // Assert
    await expect(page.getByRole("dialog")).toBeHidden();
    await expect(section.getByText(cause)).toBeVisible();
    await expect(section.getByText(ST22.deces.libelleImputabilite)).toBeVisible();
    await expect(section.getByRole("button", { name: "Déclarer le décès" })).toHaveCount(0);
    await verifierConformite(page);
  });

  test("le rapport de mortalité montre la cause et le diagnostic des 30 jours, filtré par installation", async ({ page, request }) => {
    // Parcours long (référentiel, patient, cas, décès, rapport, contrôle axe-core) : délai triplé.
    test.slow();

    // Arrange
    const programmes = await catalogueFixe(request, ST22.tenant, ST03.programmes.catalogue.code, ST03.programmes.catalogue.libelle);
    const programme = await valeurDuCatalogue({ api: request, tenant: ST22.tenant, catalogue: programmes }, ST02.programme);
    await designerProgrammes(request, ST22.tenant, programmes);
    const code = valeurUnique(ST22.installationRapport.gabaritCode);
    const installation = await installationFixe(request, ST22.tenant, { code, nom: ST22.installationRapport.nom, unites: [] });
    const patient = (await creerPatient(request, ST22.tenant, ST22.patient)).id;
    await declarerCas(request, ST22.tenant, { patientId: patient, programmeId: programme, installationId: installation, debut: ST22.debutCas });
    const cause = valeurUnique(ST22.deces.gabaritCause);
    await declarerDeces(request, ST22.tenant, patient, { installationId: installation, date: ST22.deces.date, cause,
      imputabilite: ST22.deces.imputabilite });
    await page.goto("/analytique/mortalite");
    await page.getByLabel("Début").fill(ST22.periode.debut);
    await page.getByLabel("Fin").fill(ST22.periode.fin);
    await page.getByLabel("Installation").selectOption({ label: `${code} — ${ST22.installationRapport.nom}` });

    // Act
    await page.getByRole("button", { name: "Afficher le rapport" }).click();

    // Assert
    const totaux = page.getByRole("group", { name: "Totaux de la période" });
    await expect(totaux).toContainText(`Décès${ST22.attendus.totaux.deces}`);
    await expect(totaux).toContainText(`Attribuables${ST22.attendus.totaux.attribuables}`);
    const ligne = page.getByRole("row", { name: new RegExp(cause) });
    await expect(ligne).toContainText(ST22.deces.libelleImputabilite);
    await expect(ligne).toContainText(ST22.debutCas);
    await expect(ligne.getByRole("link", { name: /Voir la fiche/ })).toHaveAttribute("href", `/patients/${patient}`);
    await verifierConformite(page);
  });

  test("un décès reçu de l'ADT (PID-29, PID-30) s'affiche « reçu de l'ADT » puis se complète dans la fiche (ST-34)", async ({ page, request }) => {
    // Messages ADT, rapport, fiche, modale et trois contrôles axe-core : délai triplé.
    test.slow();

    // Arrange
    const { adt } = ST22;
    await installationFixe(request, ST22.tenant, { ...adt.installation, connecteur: adt.connecteur });
    const jour = new Date(Date.UTC(adt.anneeDeces, 0, 2 + (Number(valeurUnique("###")) % 360), 14, 0));
    const moment = jour.toISOString().slice(0, 16).replace(/[-T:]/g, "");
    const date = jour.toISOString().slice(0, 10);
    const champs = { dossier: valeurUnique(adt.patient.gabaritDossier), nam: valeurUnique(adt.patient.gabaritNam), nom: nomUnique(adt.patient.nom),
      prenom: adt.patient.prenom, naissance: adt.patient.naissance, visite: valeurUnique(adt.gabaritVisite), moment,
      admission: `${date.replace(/-/g, "")}0800` };
    const admission = await envoyerHl7(request, ST22.tenant, adt.connecteur.code, messageHl7(adt.admission, { ...champs, controle: valeurUnique("DA-######") }));
    expect(admission.ok()).toBe(true);
    const sortie = await envoyerHl7(request, ST22.tenant, adt.connecteur.code, messageHl7(adt.sortieDecede, { ...champs, controle: valeurUnique("DS-######") }));
    expect(sortie.ok()).toBe(true);
    await page.goto("/analytique/mortalite");
    await page.getByLabel("Début").fill(date);
    await page.getByLabel("Fin").fill(date);
    await page.getByLabel("Installation").selectOption({ label: `${adt.installation.code} — ${adt.installation.nom}` });
    await page.getByRole("button", { name: "Afficher le rapport" }).click();
    const ligne = page.getByRole("row").filter({ hasText: `${date} · reçu de l'ADT` }).filter({ hasText: "À compléter" }).first();
    await expect(ligne).toBeVisible();
    await verifierConformite(page);
    await ligne.getByRole("link", { name: /Voir la fiche/ }).click();
    const section = page.getByRole("region", { name: "Décès" });
    await expect(section.getByText("Reçue du système d'admission (ADT)")).toBeVisible();
    await section.getByRole("button", { name: "Compléter la cause et l'imputabilité" }).click();
    const modale = page.getByRole("dialog", { name: "Compléter le décès" });
    await modale.getByLabel("Cause du décès").fill(adt.cause);
    await modale.getByLabel("Imputabilité").selectOption({ label: adt.libelleImputabilite });
    await verifierConformite(page);

    // Act
    await modale.getByRole("button", { name: "Enregistrer le complément" }).click();

    // Assert
    await expect(page.getByRole("dialog")).toBeHidden();
    await expect(section.getByText(adt.cause)).toBeVisible();
    await expect(section.getByText(date, { exact: true })).toBeVisible();
    await expect(section.getByText("Saisie dans la fiche")).toBeVisible();
    await verifierConformite(page);
  });
});
