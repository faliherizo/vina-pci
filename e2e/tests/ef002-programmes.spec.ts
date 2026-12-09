// Annexe 7.00, critères prouvés ici : A.1.2.1 (matrice e2e/donnees/exigences-fonctionnelles.json).
import { expect, test } from "../src/session";
import { catalogueFixe, creerPatientAuNam, declarerCas, designerProgrammes, installationFixe, nomUnique, valeurDuCatalogue, valeurUnique } from "../src/api";
import { joursAvant, libelleValeur } from "../src/aides";
import { verifierConformite } from "../src/conformite";
import { EF002, ST03 } from "../src/donnees";

/**
 * EF-002 — le devis cite DACD, SARM, ERV, EPC, bactériémies, influenza, gastroentérite et surveillance syndromique : chacun est une
 * valeur du catalogue des programmes du tenant (aucun programme figé dans le code), à laquelle un cas se déclare et se retrouve
 * dans la fiche du patient. Catalogue désigné partagé avec ST-02, ST-03 et ST-08.
 */
test.describe("EF-002 — programmes de surveillance exigés par le devis", () => {
  for (const programme of EF002.programmes) {
    test(`un cas « ${programme.libelle} » se déclare et figure dans la fiche du patient`, async ({ page, request }) => {
      // Arrange
      const tenant = EF002.tenant;
      const catalogue = await catalogueFixe(request, tenant, ST03.programmes.catalogue.code, ST03.programmes.catalogue.libelle);
      const valeur = await valeurDuCatalogue({ api: request, tenant, catalogue }, programme);
      await designerProgrammes(request, tenant, catalogue);
      const installation = await installationFixe(request, tenant, { ...EF002.installation, unites: [] });
      const patient = await creerPatientAuNam(request, tenant, { nom: nomUnique(EF002.patient.nom), prenom: EF002.patient.prenom,
        dateNaissance: EF002.patient.dateNaissance, nam: valeurUnique(EF002.patient.gabaritNam) });
      await declarerCas(request, tenant, { patientId: patient, programmeId: valeur, installationId: installation,
        debut: joursAvant(EF002.joursAvantDebut) });

      // Act
      await page.goto(`/patients/${patient}`);

      // Assert
      await expect(page.getByRole("table", { name: "Cas de surveillance" }).getByRole("cell", { name: libelleValeur(programme), exact: true }))
        .toBeVisible();
      await verifierConformite(page);
    });
  }
});
