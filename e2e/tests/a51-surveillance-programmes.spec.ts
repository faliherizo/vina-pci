import { expect, test, type APIRequestContext, type Page } from "../src/session";
import {
  casDuPatient, catalogueFixe, definitionFixe, designerLaboratoire, designerProgrammes, envoyerHl7, installationFixe, nomUnique,
  patientDuDossier, valeurDuCatalogue, valeurFixe, valeurUnique,
} from "../src/api";
import { verifierConformite } from "../src/conformite";
import { A51, messageHl7, ST01BIS, ST03, type ProgrammeSpin } from "../src/donnees";

const HEURE_MS = 3600 * 1000;

/** Moment HL7 (AAAAMMJJHHMM) : les résultats restent dans la fenêtre des 90 derniers jours. */
function hl7(moment: Date): string {
  const deux = (nombre: number) => String(nombre).padStart(2, "0");
  return `${String(moment.getFullYear())}${deux(moment.getMonth() + 1)}${deux(moment.getDate())}${deux(moment.getHours())}${deux(moment.getMinutes())}`;
}

/**
 * Catalogues du laboratoire (ST-01 bis) et des programmes (ST-03) complétés des valeurs du programme, et la correspondance du sexe
 * reçu par le laboratoire (sans elle, le message part en exception sur une base neuve), puis la définition fixe pour la largeur (la même
 * définition sert à chaque tir) ; rend l'identifiant de la définition.
 */
async function definition(request: APIRequestContext, programme: ProgrammeSpin, cle: string): Promise<string> {
  const { tenant } = A51;
  const source = ST01BIS.connecteur.systemeSource;
  const specimens = await catalogueFixe(request, tenant, ST01BIS.catalogues.specimens.code, ST01BIS.catalogues.specimens.libelle);
  const organismes = await catalogueFixe(request, tenant, ST01BIS.catalogues.organismes.code, ST01BIS.catalogues.organismes.libelle);
  const specimenId = await valeurFixe({ api: request, tenant, catalogue: specimens }, programme.specimen, source);
  const organismeId = await valeurFixe({ api: request, tenant, catalogue: organismes }, programme.organisme, source);
  await designerLaboratoire(request, tenant, { catalogueSpecimensId: specimens, catalogueOrganismesId: organismes,
    codesObservationOrganisme: ST01BIS.codesObservationOrganisme });
  const programmes = await catalogueFixe(request, tenant, ST03.programmes.catalogue.code, ST03.programmes.catalogue.libelle);
  const programmeId = await valeurDuCatalogue({ api: request, tenant, catalogue: programmes }, programme.programme);
  const sexes = await catalogueFixe(request, tenant, ST01BIS.sexe.catalogue.code, ST01BIS.sexe.catalogue.libelle);
  await valeurFixe({ api: request, tenant, catalogue: sexes }, ST01BIS.sexe.valeur, source);
  await designerProgrammes(request, tenant, programmes);
  return definitionFixe(request, tenant, { code: `e2e-spin-${cle}`, libelle: `${programme.programme.libelle} (E2E ${cle})`, programmeId,
    organismeId, specimenId, heures: A51.heuresDelai }, A51.approbateur);
}

/** Patient fictif admis il y a 6 jours dans l'installation dédiée, puis résultat du laboratoire prélevé 72 heures après ; rend le patient. */
async function admettreEtTransmettre(request: APIRequestContext, programme: ProgrammeSpin, valeur: string): Promise<string> {
  await installationFixe(request, A51.tenant, { ...A51.installation, unites: [A51.unite], connecteur: { ...A51.connecteur,
    systemeSource: ST01BIS.connecteur.systemeSource, typeDossier: ST01BIS.connecteur.typeDossier } });
  const admission = new Date(Date.now() - A51.joursDepuisAdmission * 24 * HEURE_MS);
  const champs = { dossier: valeurUnique(A51.patient.gabaritDossier), nom: nomUnique(A51.patient.nom), prenom: A51.patient.prenom,
    naissance: A51.patient.naissance, visite: valeurUnique(A51.visite.gabaritNumero), unite: A51.unite.code };
  await envoyerHl7(request, A51.tenant, A51.connecteur.code, messageHl7(A51.admission, { ...champs, controle: valeurUnique("A51-######"),
    admission: hl7(admission) }));
  const reponse = await envoyerHl7(request, A51.tenant, A51.connecteur.code, messageHl7(A51.resultat, { ...champs,
    controle: valeurUnique("A51-######"), identifiant: valeurUnique("E2E-R-######"), specimen: programme.specimen.codeSource,
    type: programme.observation.type, observation: programme.observation.code, valeur,
    prelevement: hl7(new Date(admission.getTime() + A51.heuresAvantPrelevement * HEURE_MS)) }));
  expect(await reponse.json()).toMatchObject({ statut: "TRAITE" });
  return await patientDuDossier(request, A51.tenant, champs.dossier) ?? "";
}

/** Organisme connu du laboratoire (valeur et correspondance), sans définition : le résultat est évalué, non mis en exception. */
async function organismeConnu(request: APIRequestContext, organisme: ProgrammeSpin["organisme"]): Promise<void> {
  const organismes = await catalogueFixe(request, A51.tenant, ST01BIS.catalogues.organismes.code, ST01BIS.catalogues.organismes.libelle);
  await valeurFixe({ api: request, tenant: A51.tenant, catalogue: organismes }, organisme, ST01BIS.connecteur.systemeSource);
}

/**
 * La fiche charge ses sept sections en parallèle ; sous la charge des tirs parallèles, la section des cas peut dépasser le délai par
 * défaut de 5 s : son chargement est attendu explicitement avant d'en lire le contenu.
 */
async function sectionDesCasChargee(page: Page): Promise<void> {
  await expect(page.getByRole("region", { name: A51.attendus.tableau }).getByRole("status")).toHaveCount(0, { timeout: 20_000 });
}

/** Cas de surveillance présentés par la fiche du patient (seuls les siens : le registre, partagé par les tirs parallèles, pagine). */
function casDeLaFiche(page: Page) {
  return page.getByRole("table", { name: A51.attendus.tableau }).getByRole("row").filter({ has: page.getByRole("cell") });
}

/**
 * A.1.2.x, A.1.6, A.5.1, A.6.2 — surveillance automatisée de chaque programme SI-SPIN, d'un résultat textuel et d'un pathogène
 * émergent ; seul un résultat conforme crée un cas ; scénarios : e2e/scenarios/a51-surveillance-programmes.md.
 */
test.describe("A.1.2 / A.5.1 — surveillance automatisée par programme", () => {
  for (const programme of A51.programmes) {
    test(`${programme.cas} : un résultat conforme fait naître un cas candidat du programme`, async ({ page, request }, infos) => {
      // Parcours long (catalogues, définition, ADT et ORU, fiche complète, contrôle axe-core) : délai triplé.
      test.slow();

      // Arrange
      const id = await definition(request, programme, `${programme.cle}-${infos.project.name}`);

      // Act
      const patient = await admettreEtTransmettre(request, programme, programme.observation.valeur);

      // Assert
      expect(await casDuPatient(request, A51.tenant, { patient, definition: id })).toHaveLength(1);
      await page.goto(`/patients/${patient}`);
    await sectionDesCasChargee(page);
      await expect(casDeLaFiche(page).first()).toContainText(programme.programme.code);
      await verifierConformite(page);
    });
  }

  test(`${A51.nonConforme.cas} : aucun cas n'est créé`, async ({ page, request }, infos) => {
    // Parcours long (catalogues, définition, ADT et ORU, fiche complète) : délai triplé.
    test.slow();

    // Arrange
    const [sarm, erv] = A51.programmes as [ProgrammeSpin, ProgrammeSpin];
    const id = await definition(request, sarm, `${A51.nonConforme.cle}-${infos.project.name}`);
    await organismeConnu(request, erv.organisme);

    // Act
    const patient = await admettreEtTransmettre(request, sarm, A51.nonConforme.valeur);

    // Assert
    expect(await casDuPatient(request, A51.tenant, { patient, definition: id })).toHaveLength(0);
    await page.goto(`/patients/${patient}`);
    await sectionDesCasChargee(page);
    await expect(page.getByText(A51.attendus.aucun)).toBeVisible();
  });
});
