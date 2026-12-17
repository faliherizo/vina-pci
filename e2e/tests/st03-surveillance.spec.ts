// Annexe 7.00, critères prouvés ici : A.1.1 (matrice e2e/donnees/exigences-fonctionnelles.json).
// Catalogue de travail, exigences prouvées ici : EF-001 (matrice e2e/donnees/exigences-catalogue.json).
import { expect, test, type APIRequestContext } from "../src/session";
import {
  casDuPatient, catalogueFixe, creerConnecteur, creerInstallation, creerUnite, definitionDuCode, designerLaboratoire,
  designerProgrammes, envoyerHl7, jetonSujet, nomUnique, patientDuDossier, publierDefinition, valeurDuCatalogue, valeurFixe,
  valeurUnique,
} from "../src/api";
import { filtrerListe } from "../src/listes";
import { verifierConformite } from "../src/conformite";
import { messageHl7, ST01BIS, ST03 } from "../src/donnees";

// Critères B de l'annexe 7.00 montrés ici (donnees/exigences-techniques.json) : B.1.12

/** Moment HL7 (AAAAMMJJHHMM) relatif à maintenant : les résultats restent dans la fenêtre des 90 derniers jours. */
function hl7(moment: Date): string {
  const deux = (nombre: number) => String(nombre).padStart(2, "0");
  return `${String(moment.getFullYear())}${deux(moment.getMonth() + 1)}${deux(moment.getDate())}${deux(moment.getHours())}${deux(moment.getMinutes())}`;
}

/** Catalogues fixes du laboratoire (ST-01 bis) et des programmes, désignés à l'identique par toutes les largeurs. */
async function preparerCatalogues(request: APIRequestContext): Promise<void> {
  const { tenant, catalogues, valeurs, connecteur } = ST01BIS;
  const specimens = await catalogueFixe(request, tenant, catalogues.specimens.code, catalogues.specimens.libelle);
  const organismes = await catalogueFixe(request, tenant, catalogues.organismes.code, catalogues.organismes.libelle);
  await valeurFixe({ api: request, tenant, catalogue: specimens }, valeurs.specimen, connecteur.systemeSource);
  await valeurFixe({ api: request, tenant, catalogue: organismes }, valeurs.organisme, connecteur.systemeSource);
  const sexes = await catalogueFixe(request, tenant, ST01BIS.sexe.catalogue.code, ST01BIS.sexe.catalogue.libelle);
  await valeurFixe({ api: request, tenant, catalogue: sexes }, ST01BIS.sexe.valeur, connecteur.systemeSource);
  await designerLaboratoire(request, tenant, { catalogueSpecimensId: specimens, catalogueOrganismesId: organismes,
    codesObservationOrganisme: ST01BIS.codesObservationOrganisme });
  const programmes = await catalogueFixe(request, ST03.tenant, ST03.programmes.catalogue.code, ST03.programmes.catalogue.libelle);
  await valeurDuCatalogue({ api: request, tenant: ST03.tenant, catalogue: programmes }, ST03.programmes.valeur);
  await designerProgrammes(request, ST03.tenant, programmes);
}

test.describe("ST-03 — définitions de surveillance et évaluation des résultats", () => {
  test("une définition rédigée dans l'interface, publiée par une autre personne, crée un cas à la réception d'un ORU (CA-1, CA-5)",
    async ({ page, request }) => {
      // Parcours le plus long de la suite (catalogues, deux sujets, ADT et ORU, trois contrôles axe-core) : délai triplé.
      test.slow();

      // Arrange
      await preparerCatalogues(request);
      const code = valeurUnique(ST03.definition.gabaritCode);
      await page.goto("/administration/surveillance");
      await page.getByRole("button", { name: "Nouvelle définition" }).click();
      const creation = page.getByRole("dialog");
      await creation.getByLabel("Code").fill(code);
      await creation.getByLabel("Libellé (français)").fill(ST03.definition.libelle);
      await creation.getByLabel("Programme").selectOption({ label: `${ST03.programmes.valeur.code} — ${ST03.programmes.valeur.libelle}` });
      await creation.getByRole("button", { name: "Enregistrer la définition" }).click();
      await filtrerListe(page, code);
      await page.getByRole("button", { name: `Rédiger une version de ${code}` }).click();
      const version = page.getByRole("dialog");
      await version.getByRole("checkbox", { name: `${ST01BIS.valeurs.organisme.code} — ${ST01BIS.valeurs.organisme.libelle}` }).check();
      await version.getByRole("checkbox", { name: `${ST01BIS.valeurs.specimen.code} — ${ST01BIS.valeurs.specimen.libelle}` }).check();
      await version.getByLabel("Délai minimal depuis l'admission (heures)").fill(ST03.definition.heures);
      await verifierConformite(page);
      await version.getByRole("button", { name: "Enregistrer le brouillon" }).click();
      await page.getByRole("button", { name: `Approuver et publier ${code}` }).click();
      const publication = page.getByRole("dialog");
      await publication.getByRole("button", { name: "Approuver et publier" }).click();
      await expect(publication.getByRole("alert")).toContainText(ST03.attendus.autoApprobation);
      await verifierConformite(page);
      const definition = await definitionDuCode(request, ST03.tenant, code) ?? "";
      expect((await publierDefinition(request, jetonSujet(ST03.tenant, ST03.approbateur), definition, "2020-01-01")).status()).toBe(200);
      const codeInstallation = valeurUnique(ST03.installation.gabaritCode);
      const installation = await creerInstallation(request, ST03.tenant, codeInstallation, ST03.installation.nom);
      await creerUnite(request, ST03.tenant, installation, ST03.unite);
      const connecteur = valeurUnique(ST01BIS.connecteur.gabaritCode);
      await creerConnecteur(request, ST03.tenant, { code: connecteur, nom: ST01BIS.connecteur.nom,
        systemeSource: ST01BIS.connecteur.systemeSource, installationId: installation, typeDossier: ST01BIS.connecteur.typeDossier });
      const admission = new Date(Date.now() - 6 * 24 * 3600 * 1000);
      const champs = { dossier: valeurUnique(ST03.patient.gabaritDossier), nom: nomUnique(ST03.patient.nom), prenom: ST03.patient.prenom,
        naissance: ST03.patient.naissance, visite: valeurUnique(ST03.visite.gabaritNumero), unite: ST03.unite.code };
      await envoyerHl7(request, ST03.tenant, connecteur, messageHl7(ST03.admission, { ...champs,
        controle: valeurUnique("ADT-######"), admission: hl7(admission) }));

      // Act
      const reponse = await envoyerHl7(request, ST03.tenant, connecteur, messageHl7(ST03.resultat, { ...champs,
        controle: valeurUnique("ORU-######"), identifiant: valeurUnique("E2E-R-######"),
        prelevement: hl7(new Date(admission.getTime() + ST03.heuresAvantPrelevement * 3600 * 1000)) }));

      // Assert
      expect(await reponse.json()).toMatchObject({ statut: "TRAITE" });
      const patient = await patientDuDossier(request, ST03.tenant, champs.dossier) ?? "";
      expect(await casDuPatient(request, ST03.tenant, { patient, definition })).toHaveLength(1);
      await page.reload();
      await filtrerListe(page, code);
      await expect(page.getByRole("row").filter({ hasText: code }).getByRole("cell", { name: ST03.attendus.versionPubliee }))
        .toBeVisible();
      await verifierConformite(page);
    });
});
