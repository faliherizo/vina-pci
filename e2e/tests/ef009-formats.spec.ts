// Annexe 7.00, critères prouvés ici : A.1.7.1 (matrice e2e/donnees/exigences-fonctionnelles.json).
import { readFile } from "node:fs/promises";
import { expect, test } from "../src/session";
import { catalogueFixe, creerPatientAuNam, declarerCas, designerProgrammes, installationFixe, nomUnique, valeurDuCatalogue, valeurUnique } from "../src/api";
import { joursAvant, libelleValeur } from "../src/aides";
import { verifierConformite } from "../src/conformite";
import { EF009, ST02, ST03 } from "../src/donnees";

// Critères B de l'annexe 7.00 montrés ici (donnees/exigences-techniques.json) : B.1.8, B.2.4

/**
 * EF-009 — extraction vers Word, Excel et PowerPoint : la liste des cas d'un programme est remise dans chaque format proposé,
 * fichier nommé d'après la période, au contenu du format attendu (archive OOXML « PK » pour la suite Microsoft).
 */
test.describe("EF-009 — extraction vers la suite Microsoft", () => {
  for (const format of EF009.formats) {
    test(`la liste des cas s'extrait en ${format.format} (${format.application})`, async ({ page, request }) => {
      // Arrange
      const tenant = EF009.tenant;
      const catalogue = await catalogueFixe(request, tenant, ST03.programmes.catalogue.code, ST03.programmes.catalogue.libelle);
      const programme = await valeurDuCatalogue({ api: request, tenant, catalogue }, ST02.programme);
      await designerProgrammes(request, tenant, catalogue);
      const installation = await installationFixe(request, tenant, { ...EF009.installation, unites: [] });
      const patient = await creerPatientAuNam(request, tenant, { nom: nomUnique(EF009.patient.nom), prenom: EF009.patient.prenom,
        dateNaissance: EF009.patient.dateNaissance, nam: valeurUnique(EF009.patient.gabaritNam) });
      await declarerCas(request, tenant, { patientId: patient, programmeId: programme, installationId: installation,
        debut: joursAvant(EF009.joursAvantCas) });
      await page.goto("/analytique/exports");
      const formulaire = page.getByRole("form", { name: "Préparer une extraction" });
      await formulaire.getByLabel("Programme de surveillance").selectOption({ label: libelleValeur(ST02.programme) });
      await formulaire.getByLabel("Format").selectOption(format.format);
      await formulaire.getByLabel("Premier jour").fill(joursAvant(EF009.joursPeriode));
      await formulaire.getByLabel("Dernier jour").fill(joursAvant(0));
      const telechargement = page.waitForEvent("download");

      // Act
      await formulaire.getByRole("button", { name: "Exporter" }).click();

      // Assert
      const fichier = await telechargement;
      expect(fichier.suggestedFilename()).toMatch(new RegExp(`${EF009.gabaritFichier}${format.extension}$`));
      const contenu = await readFile(await fichier.path());
      expect(contenu.length).toBeGreaterThan(0);
      expect(contenu.subarray(0, format.signature.length).toString("latin1")).toBe(format.signature);
      await verifierConformite(page);
    });
  }
});
