import { expect, test, type APIRequestContext, type Page } from "@playwright/test";
import {
  casDeclaresDuPatient, catalogueFixe, creerPatientAuNam, deciderCas, designerProgrammes, installationFixe, nomUnique,
  valeurDuCatalogue, valeurUnique,
} from "../src/api";
import { verifierConformite } from "../src/conformite";
import { ST02, ST03 } from "../src/donnees";

/** Date locale AAAA-MM-JJ, tant de jours avant aujourd'hui (une date de début n'est jamais future). */
function joursAvant(jours: number): string {
  const moment = new Date(Date.now() - jours * 24 * 3600 * 1000);
  const deux = (nombre: number) => String(nombre).padStart(2, "0");
  return `${String(moment.getFullYear())}-${deux(moment.getMonth() + 1)}-${deux(moment.getDate())}`;
}

const libelle = (valeur: { readonly code: string; readonly libelle: string }) => `${valeur.code} — ${valeur.libelle}`;

/** Catalogues fixes du tenant de démonstration (programmes de ST-03, états, motifs), identiques pour toutes les largeurs ; rend le motif. */
async function preparerCatalogues(request: APIRequestContext): Promise<string> {
  const programmes = await catalogueFixe(request, ST02.tenant, ST03.programmes.catalogue.code, ST03.programmes.catalogue.libelle);
  await valeurDuCatalogue({ api: request, tenant: ST02.tenant, catalogue: programmes }, ST03.programmes.valeur);
  await valeurDuCatalogue({ api: request, tenant: ST02.tenant, catalogue: programmes }, ST02.programme);
  await designerProgrammes(request, ST02.tenant, programmes);
  const etats = await catalogueFixe(request, ST02.tenant, ST02.catalogues.etats.code, ST02.catalogues.etats.libelle);
  for (const etat of Object.values(ST02.etats)) await valeurDuCatalogue({ api: request, tenant: ST02.tenant, catalogue: etats }, etat);
  const motifs = await catalogueFixe(request, ST02.tenant, ST02.catalogues.motifs.code, ST02.catalogues.motifs.libelle);
  return valeurDuCatalogue({ api: request, tenant: ST02.tenant, catalogue: motifs }, ST02.motif);
}

/** Configure le workflow dans l'interface (CA-7) : idempotent, `check` ne décoche jamais une transition déjà permise. */
async function configurerWorkflow(page: Page): Promise<void> {
  await page.goto("/administration/surveillance");
  await page.getByRole("button", { name: "Configurer le workflow des cas" }).click();
  const workflow = page.getByRole("dialog");
  await workflow.getByLabel("Catalogue des états").selectOption({ label: libelle(ST02.catalogues.etats) });
  await workflow.getByLabel("Catalogue des motifs de décision").selectOption({ label: libelle(ST02.catalogues.motifs) });
  await workflow.getByRole("button", { name: "Enregistrer les catalogues" }).click();
  await workflow.getByLabel("État initial d'un cas sans décision").selectOption({ label: libelle(ST02.etats.initial) });
  for (const arrivee of [ST02.etats.confirme, ST02.etats.exclu]) {
    await workflow.getByRole("checkbox", { name: `${libelle(ST02.etats.initial)} → ${libelle(arrivee)}` }).check();
  }
  await verifierConformite(page);
  await workflow.getByRole("button", { name: "Enregistrer les règles" }).click();
  await expect(page.getByRole("dialog")).toBeHidden();
}

test.describe("ST-02 — validation des cas et déclaration manuelle", () => {
  test("un cas déclaré dans la fiche, corrigé, puis confirmé au registre selon le workflow du tenant (CA-1, CA-4 à CA-8)",
    async ({ page, request }) => {
      // Parcours long (préparation, configuration, trois modales, contrôles axe-core) : délai triplé.
      test.slow();

      // Arrange
      const motif = await preparerCatalogues(request);
      await configurerWorkflow(page);
      const codeInstallation = ST02.installation.code;
      await installationFixe(request, ST02.tenant, { ...ST02.installation, unites: [] });
      const patient = await creerPatientAuNam(request, ST02.tenant, { nom: nomUnique(ST02.patient.nom), prenom: ST02.patient.prenom,
        dateNaissance: ST02.patient.dateNaissance, nam: valeurUnique(ST02.patient.gabaritNam) });
      await page.goto(`/patients/${patient}`);
      await page.getByRole("button", { name: "Déclarer un cas" }).click();
      const declaration = page.getByRole("dialog");
      await declaration.getByLabel("Programme").selectOption({ label: libelle(ST02.programme) });
      await declaration.getByLabel("Installation").selectOption({ label: `${codeInstallation} — ${ST02.installation.nom}` });
      await declaration.getByLabel("Date de début").fill(joursAvant(ST02.joursAvantDebut + 1));
      await verifierConformite(page);
      await declaration.getByRole("button", { name: "Enregistrer le cas" }).click();
      await expect(page.getByRole("dialog")).toBeHidden();
      await page.getByRole("button", { name: `Corriger le cas ${libelle(ST02.programme)} du ${joursAvant(ST02.joursAvantDebut + 1)}` })
        .click();
      await page.getByRole("dialog").getByLabel("Date de début").fill(joursAvant(ST02.joursAvantDebut));
      await page.getByRole("dialog").getByRole("button", { name: "Enregistrer le cas" }).click();
      await expect(page.getByRole("dialog")).toBeHidden();
      await page.goto("/surveillance/cas");
      const ligneDuPatient = () => page.getByRole("row").filter({ has: page.locator(`a[href="/patients/${patient}"]`) });
      await ligneDuPatient().getByRole("button", { name: `Ouvrir le cas ${libelle(ST02.programme)} du ${joursAvant(ST02.joursAvantDebut)}` }).click();
      const decision = page.getByRole("dialog");
      await expect(decision.getByText(ST02.attendus.etatInitial)).toBeVisible();
      await decision.getByLabel("Décision (état d'arrivée)").selectOption({ label: libelle(ST02.etats.confirme) });
      await decision.getByLabel("Motif").selectOption({ label: libelle(ST02.motif) });
      await verifierConformite(page);

      // Act
      await decision.getByRole("button", { name: "Enregistrer la décision" }).click();

      // Assert
      await expect(page.getByRole("dialog")).toBeHidden();
      await expect(ligneDuPatient().getByRole("cell", { name: libelle(ST02.etats.confirme) })).toBeVisible();
      const [cas] = await casDeclaresDuPatient(request, ST02.tenant, patient);
      expect(cas).toMatchObject({ version: 2, debut: joursAvant(ST02.joursAvantDebut) });
      const concurrente = await deciderCas(request, ST02.tenant, cas?.id ?? "", { version: 1, etatId: cas?.etatId, motifId: motif });
      expect(concurrente.status()).toBe(409);
      expect(await concurrente.json()).toMatchObject({ code: ST02.attendus.versionPerimee });
      await page.goto(`/patients/${patient}`);
      await expect(page.getByRole("table", { name: "Cas de surveillance" })).toBeVisible();
      await expect(page.getByRole("button", { name: /Corriger le cas/ })).toHaveCount(0);
      await verifierConformite(page);
    });
});
