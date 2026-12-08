import { expect, type APIRequestContext } from "./session";
import {
  catalogueFixe, definitionFixe, designerLaboratoire, designerProgrammes, envoyerHl7, installationFixe, nomUnique, patientDuDossier,
  valeurDuCatalogue, valeurFixe, valeurUnique,
} from "./api";
import { A51, messageHl7, ST01BIS, ST03, type ProgrammeSpin } from "./donnees";

const HEURE_MS = 3600 * 1000;

/** Moment HL7 (AAAAMMJJHHMM) : les résultats restent dans la fenêtre des 90 derniers jours. */
export function hl7(moment: Date): string {
  const deux = (nombre: number) => String(nombre).padStart(2, "0");
  return `${String(moment.getFullYear())}${deux(moment.getMonth() + 1)}${deux(moment.getDate())}${deux(moment.getHours())}${deux(moment.getMinutes())}`;
}

/** Valeurs du programme, de l'organisme et du spécimen qu'une définition de surveillance désigne. */
export interface ReferencesProgramme { readonly programmeId: string; readonly organismeId: string; readonly specimenId: string }

/**
 * Catalogues du laboratoire (ST-01 bis) et des programmes (ST-03) complétés des valeurs du programme, et la correspondance du sexe
 * reçu par le laboratoire (sans elle, le message part en exception sur une base neuve) ; préparation idempotente, commune aux largeurs.
 */
export async function referencesDuProgramme(request: APIRequestContext, programme: ProgrammeSpin): Promise<ReferencesProgramme> {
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
  return { programmeId, organismeId, specimenId };
}

/** Définition fixe du programme pour une clé (la même définition sert à chaque tir) ; rend son identifiant. */
export async function definitionDuProgramme(request: APIRequestContext, programme: ProgrammeSpin, cle: string): Promise<string> {
  const references = await referencesDuProgramme(request, programme);
  return definitionFixe(request, A51.tenant, { code: `e2e-spin-${cle}`, libelle: `${programme.programme.libelle} (E2E ${cle})`,
    ...references, heures: A51.heuresDelai }, A51.approbateur);
}

/** Installation dédiée des programmes SI-SPIN, son unité et son connecteur de laboratoire (fixes) ; rend l'installation. */
export function installationDesProgrammes(request: APIRequestContext): Promise<string> {
  return installationFixe(request, A51.tenant, { ...A51.installation, unites: [A51.unite], connecteur: { ...A51.connecteur,
    systemeSource: ST01BIS.connecteur.systemeSource, typeDossier: ST01BIS.connecteur.typeDossier } });
}

/** Patient fictif admis il y a 6 jours dans l'installation dédiée, puis résultat du laboratoire prélevé 72 heures après ; rend le patient. */
export async function admettreEtTransmettre(request: APIRequestContext, programme: ProgrammeSpin, valeur: string): Promise<string> {
  await installationDesProgrammes(request);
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
  // Un patient introuvable ferait passer à vide toute assertion d'absence (« aucun cas pour ce patient ») : il arrête le test.
  const patient = await patientDuDossier(request, A51.tenant, champs.dossier);
  if (patient === undefined) throw new Error("Patient admis introuvable par son dossier");
  return patient;
}

/** Organisme connu du laboratoire (valeur et correspondance), sans définition : le résultat est évalué, non mis en exception. */
export async function organismeConnu(request: APIRequestContext, organisme: ProgrammeSpin["organisme"]): Promise<void> {
  const organismes = await catalogueFixe(request, A51.tenant, ST01BIS.catalogues.organismes.code, ST01BIS.catalogues.organismes.libelle);
  await valeurFixe({ api: request, tenant: A51.tenant, catalogue: organismes }, organisme, ST01BIS.connecteur.systemeSource);
}
