import { joursAvant } from "./aides";
import ecrans from "../donnees/ecrans.json" with { type: "json" };
import mesureCollisions from "../donnees/mesure-collisions.json" with { type: "json" };
import b111 from "../donnees/b111-reseau-etendu.json" with { type: "json" };
import mt01 from "../donnees/mt01-locataires.json" with { type: "json" };
import mt03 from "../donnees/mt03-installations.json" with { type: "json" };
import mt04 from "../donnees/mt04-catalogues.json" with { type: "json" };
import mt07 from "../donnees/mt07-acces.json" with { type: "json" };
import st69 from "../donnees/st69-gestion-roles.json" with { type: "json" };
import st01 from "../donnees/st01-messages.json" with { type: "json" };
import st01bis from "../donnees/st01bis-resultats.json" with { type: "json" };
import st04 from "../donnees/st04-parcours.json" with { type: "json" };
import st05 from "../donnees/st05-portages.json" with { type: "json" };
import st13bis from "../donnees/st13bis-sexe.json" with { type: "json" };
import st14 from "../donnees/st14-authentification.json" with { type: "json" };
import st16 from "../donnees/st16-sejours.json" with { type: "json" };
import st16b from "../donnees/st16-taux-ventiles.json" with { type: "json" };
import st27 from "../donnees/st27-ventilation-par-periode.json" with { type: "json" };
import st36b from "../donnees/st36b-axes-ventilation.json" with { type: "json" };
import st17 from "../donnees/st17-contacts.json" with { type: "json" };
import st06 from "../donnees/st06-eclosions.json" with { type: "json" };
import st08 from "../donnees/st08-indicateurs.json" with { type: "json" };
import mt05 from "../donnees/mt05-journal.json" with { type: "json" };
import mt06 from "../donnees/mt06-tableau-de-bord.json" with { type: "json" };
import mt06b from "../donnees/mt06b-formulaires.json" with { type: "json" };
import mt08 from "../donnees/mt08-notifications.json" with { type: "json" };
import mt08b from "../donnees/mt08b-retention.json" with { type: "json" };
import mt08c from "../donnees/mt08c-archivage.json" with { type: "json" };
import mt11 from "../donnees/mt11-aide.json" with { type: "json" };
import st15 from "../donnees/st15-mllp.json" with { type: "json" };
import eft006 from "../donnees/eft006-multi-tenant.json" with { type: "json" };
import eft007 from "../donnees/eft007-contexte-tenant.json" with { type: "json" };
import st18 from "../donnees/st18-readmissions.json" with { type: "json" };
import st19 from "../donnees/st19-evenements.json" with { type: "json" };
import mt09 from "../donnees/mt09-export.json" with { type: "json" };
import mt09b from "../donnees/mt09b-destruction.json" with { type: "json" };
import mt09c from "../donnees/mt09c-preuves.json" with { type: "json" };
import mt01bis from "../donnees/mt01bis-console.json" with { type: "json" };
import st12a from "../donnees/st12a-securite.json" with { type: "json" };
import st07a from "../donnees/st07a-transmissions.json" with { type: "json" };
import st76 from "../donnees/st76-spin-manuel.json" with { type: "json" };
import mt02ter from "../donnees/mt02ter-connexion.json" with { type: "json" };
import ef002 from "../donnees/ef002-programmes.json" with { type: "json" };
import ef003 from "../donnees/ef003-procedures.json" with { type: "json" };
import ef003actes from "../donnees/ef003-actes.json" with { type: "json" };
import ef006 from "../donnees/ef006-statut-porteur.json" with { type: "json" };
import ef007 from "../donnees/ef007-pathogene.json" with { type: "json" };
import ef012consolide from "../donnees/ef012-flux-consolide.json" with { type: "json" };
import ef019 from "../donnees/ef019-regles.json" with { type: "json" };
import ef027activation from "../donnees/ef027-activation.json" with { type: "json" };
import ef009 from "../donnees/ef009-formats.json" with { type: "json" };
import ef012 from "../donnees/ef012-sources.json" with { type: "json" };
import ef014 from "../donnees/ef014-droits.json" with { type: "json" };
import ef020 from "../donnees/ef020-recherche.json" with { type: "json" };
import ef027 from "../donnees/ef027-sensibilite.json" with { type: "json" };
import mt10a from "../donnees/mt10a-modules.json" with { type: "json" };
import st65 from "../donnees/st65-console-plateforme.json" with { type: "json" };
import st31 from "../donnees/st31-jeu-reference.json" with { type: "json" };
import mt10b from "../donnees/mt10b-offres.json" with { type: "json" };
import mt12a from "../donnees/mt12a-fournisseur.json" with { type: "json" };
import mt10c from "../donnees/mt10c-facturation.json" with { type: "json" };
import st10 from "../donnees/st10-migration.json" with { type: "json" };
import st03bis from "../donnees/st03bis-expositions.json" with { type: "json" };
import st02 from "../donnees/st02-cas.json" with { type: "json" };
import st03 from "../donnees/st03-surveillance.json" with { type: "json" };
import st13 from "../donnees/st13-patients.json" with { type: "json" };
import ef025 from "../donnees/ef025-recherche-identifiant.json" with { type: "json" };
import ef017 from "../donnees/ef017-portee-installation.json" with { type: "json" };
import a51 from "../donnees/a51-surveillance-programmes.json" with { type: "json" };
import a74 from "../donnees/a74-comparaison-courbes.json" with { type: "json" };
import st35 from "../donnees/st35-comparaison-courbes.json" with { type: "json" };
import a15 from "../donnees/a15-ventilation-specialite.json" with { type: "json" };
import a410 from "../donnees/a410-sejours-duree.json" with { type: "json" };
import a77 from "../donnees/a77-nouvel-agent.json" with { type: "json" };
import st20 from "../donnees/st20-sejours-profil.json" with { type: "json" };
import st21 from "../donnees/st21-interventions.json" with { type: "json" };
import st37 from "../donnees/st37-chirurgien.json" with { type: "json" };
import st38b from "../donnees/st38b-vue-consolidee.json" with { type: "json" };
import st44 from "../donnees/st44-simulateurs.json" with { type: "json" };
import st22 from "../donnees/st22-mortalite.json" with { type: "json" };
import st23 from "../donnees/st23-alerte-complication.json" with { type: "json" };
import st41 from "../donnees/st41-bandeau-arret.json" with { type: "json" };
import st47 from "../donnees/st47-reprise.json" with { type: "json" };
import st48 from "../donnees/st48-reprise-precautions.json" with { type: "json" };
import st49 from "../donnees/st49-reprise-cas.json" with { type: "json" };
import st50 from "../donnees/st50-reprise-eclosions.json" with { type: "json" };
import st51 from "../donnees/st51-rendez-vous-attendus.json" with { type: "json" };
import st68 from "../donnees/st68-billetterie.json" with { type: "json" };
import st77 from "../donnees/st77-comptes-odbc.json" with { type: "json" };
import st78 from "../donnees/st78-theme.json" with { type: "json" };
import st67 from "../donnees/st67-profils-demonstration.json" with { type: "json" };
import a41 from "../donnees/a41-organismes-resistants.json" with { type: "json" };
import a52 from "../donnees/a52-revision-definition.json" with { type: "json" };
import a31 from "../donnees/a31-nomenclature-spin.json" with { type: "json" };
import exigencesFonctionnelles from "../donnees/exigences-fonctionnelles.json" with { type: "json" };
import exigencesCatalogue from "../donnees/exigences-catalogue.json" with { type: "json" };
import exigencesTechniques from "../donnees/exigences-techniques.json" with { type: "json" };
import st45 from "../donnees/st45-extraction.json" with { type: "json" };
import ef023 from "../donnees/ef023-patient-refus.json" with { type: "json" };
import ef001 from "../donnees/ef001-surveillance-refus.json" with { type: "json" };
import ef004 from "../donnees/ef004-parcours-refus.json" with { type: "json" };
import ef008 from "../donnees/ef008-rapports-refus.json" with { type: "json" };
import ef012r from "../donnees/ef012-referentiels-refus.json" with { type: "json" };

/** Données de test lues depuis JSON et validées au chargement : aucun littéral métier dans les tests (normes §6.2). */
/** Écran contrôlé à chaque largeur ; `estAvecAide` : bouton « Aide » du bandeau (toute page sous session, MT-11). */
export interface Ecran { readonly nom: string; readonly chemin: string; readonly titre: string; readonly estAvecAide: boolean }
export interface IdentifiantGabarit {
  readonly codeType: string; readonly libelle: string; readonly gabaritValeur: string; readonly visibles: number;
  readonly installationId?: string;
}
export interface PatientGabarit {
  readonly cas: string; readonly gabaritNom: string; readonly prenom: string; readonly dateNaissance: string;
  readonly identifiants: readonly IdentifiantGabarit[];
}
export interface TypeAttendu { readonly code: string; readonly libelle: string; readonly sensibilite: string; readonly etat: string }

function exiger(condition: boolean, message: string): void {
  if (!condition) throw new Error(`Données E2E invalides : ${message}`);
}

function texte(valeur: unknown, champ: string): string {
  exiger(typeof valeur === "string" && valeur.length > 0, `${champ} doit être un texte non vide`);
  return valeur as string;
}

function valeursAuGabarit(gabarit: string): void {
  exiger(/#/.test(gabarit), `le gabarit « ${gabarit} » doit contenir des # (chiffres générés au tir)`);
}

/** ST-57 — tableau débordant d'un écran étroit : focalisable et nommé. */
export const TABLEAU_DEBORDANT = { chemin: texte(ecrans.tableauDebordant.chemin, "tableauDebordant.chemin"),
  titre: texte(ecrans.tableauDebordant.titre, "tableauDebordant.titre"), tableau: texte(ecrans.tableauDebordant.tableau, "tableauDebordant.tableau"),
  largeurMaximale: ecrans.tableauDebordant.largeurMaximale };
exiger(ecrans.ecrans.some((ecran) => ecran.chemin === ecrans.tableauDebordant.chemin), "tableauDebordant : écran inscrit");

export const ECRANS: readonly Ecran[] = ecrans.ecrans.map((ecran) => ({
  nom: texte(ecran.nom, "ecrans[].nom"), chemin: texte(ecran.chemin, "ecrans[].chemin"), titre: texte(ecran.titre, "ecrans[].titre"),
  estAvecAide: ecran.aide !== false,
}));

const PATIENTS_ST13 = st13.patients.map((patient): PatientGabarit => {
  exiger(patient.identifiants.length === 1, `« ${patient.cas} » : un identifiant par cas de test`);
  patient.identifiants.forEach((identifiant) => { valeursAuGabarit(identifiant.gabaritValeur); });
  exiger(/^\d{4}-\d{2}-\d{2}$/.test(patient.dateNaissance), `dateNaissance de « ${patient.cas} »`);
  return { ...patient, cas: texte(patient.cas, "patients[].cas"), gabaritNom: texte(patient.gabaritNom, "gabaritNom") };
});
const PREMIER_PATIENT = PATIENTS_ST13[0];
exiger(PREMIER_PATIENT !== undefined, "au moins un patient ST-13");

export const ST13 = {
  tenant: texte(st13.tenant, "tenant"),
  tenantVoisin: texte(st13.tenantVoisin, "tenantVoisin"),
  typeVoisin: st13.typeVoisin as Readonly<Record<string, unknown>>,
  premierPatient: PREMIER_PATIENT as PatientGabarit,
  patients: PATIENTS_ST13,
  motif: texte(st13.demasquage.motif, "demasquage.motif"),
  typesAttendus: st13.typesAttendus.map((type): TypeAttendu => ({
    code: texte(type.code, "code"), libelle: texte(type.libelle, "libelle"),
    sensibilite: texte(type.sensibilite, "sensibilite"), etat: texte(type.etat, "etat"),
  })),
};

export interface InstallationGabarit { readonly cas: string; readonly gabaritCode: string; readonly nom: string }

/** Structure fixe (code sans gabarit), réutilisée d'un tir à l'autre. */
function structureFixe(fixe: { code: string; nom: string }, champ: string): void {
  exiger(/^[A-Z0-9][A-Z0-9_-]{0,29}$/.test(fixe.code), `${champ}.code conforme au code de structure`);
  exiger(fixe.nom.trim().length >= 2, `${champ}.nom d'au moins deux caractères`);
}

function structure(gabarit: { gabaritCode: string; nom: string }, champ: string): void {
  valeursAuGabarit(gabarit.gabaritCode);
  exiger(/^[A-Z0-9][A-Z0-9_#-]{0,29}$/.test(gabarit.gabaritCode), `${champ}.gabaritCode conforme au code de structure`);
  exiger(gabarit.nom.trim().length >= 2, `${champ}.nom d'au moins deux caractères`);
}

const INSTALLATIONS_MT03 = mt03.installations.map((installation): InstallationGabarit => {
  structure(installation, "installations[]");
  return { ...installation, cas: texte(installation.cas, "installations[].cas") };
});
const [CREATION, DOUBLON, FERMETURE] = INSTALLATIONS_MT03;
exiger(FERMETURE !== undefined, "au moins trois installations MT-03 (création, doublon, fermeture)");
structure(mt03.unite, "unite");
exiger(/^\d{4}-\d{2}-\d{2}$/.test(mt03.fermeture.date), "fermeture.date au format AAAA-MM-JJ");

export const MT03 = {
  tenant: texte(mt03.tenant, "tenant"),
  tenantVoisin: texte(mt03.tenantVoisin, "tenantVoisin"),
  creation: CREATION as InstallationGabarit,
  doublon: DOUBLON as InstallationGabarit,
  fermeture: FERMETURE as InstallationGabarit,
  unite: mt03.unite,
  dateFermeture: mt03.fermeture.date,
  attendus: {
    active: texte(mt03.attendus.active, "attendus.active"),
    inactive: texte(mt03.attendus.inactive, "attendus.inactive"),
    codeDejaUtilise: texte(mt03.attendus.codeDejaUtilise, "attendus.codeDejaUtilise"),
    installationFermee: texte(mt03.attendus.installationFermee, "attendus.installationFermee"),
  },
};

export interface ValeurGabarit { readonly cas: string; readonly gabaritCode: string; readonly libelle: string }

const DATE = /^\d{4}-\d{2}-\d{2}$/;
valeursAuGabarit(mt04.catalogue.gabaritCode);
exiger(/^[a-z0-9][a-z0-9#-]{0,39}$/.test(mt04.catalogue.gabaritCode), "catalogue.gabaritCode conforme au code de catalogue");
const VALEURS_MT04 = mt04.valeurs.map((valeur): ValeurGabarit => {
  valeursAuGabarit(valeur.gabaritCode);
  exiger(/^[A-Z0-9][A-Z0-9_.#-]{0,39}$/.test(valeur.gabaritCode), `valeurs[].gabaritCode de « ${valeur.cas} »`);
  return { cas: texte(valeur.cas, "valeurs[].cas"), gabaritCode: valeur.gabaritCode, libelle: texte(valeur.libelle, "valeurs[].libelle") };
});
const [PREMIERE_VALEUR, SECONDE_VALEUR] = VALEURS_MT04;
exiger(SECONDE_VALEUR !== undefined, "au moins deux valeurs MT-04 (cible, puis cible de remplacement)");
valeursAuGabarit(mt04.correspondance.gabaritCodeSource);
valeursAuGabarit(mt04.typeInstallation.gabaritCode);
exiger(DATE.test(mt04.retrait.date) && DATE.test(mt04.remplacement.date), "dates de retrait et de remplacement au format AAAA-MM-JJ");
exiger(/^\d{1,4}$/.test(mt04.donneesReference.ordreValeur), "donneesReference.ordreValeur de 0 à 9999");

export const MT04 = {
  tenant: texte(mt04.tenant, "tenant"),
  tenantVoisin: texte(mt04.tenantVoisin, "tenantVoisin"),
  catalogue: { gabaritCode: mt04.catalogue.gabaritCode, libelle: texte(mt04.catalogue.libelle, "catalogue.libelle") },
  premiereValeur: PREMIERE_VALEUR as ValeurGabarit,
  secondeValeur: SECONDE_VALEUR as ValeurGabarit,
  systemeSource: texte(mt04.correspondance.systemeSource, "correspondance.systemeSource"),
  gabaritCodeSource: mt04.correspondance.gabaritCodeSource,
  dateRetrait: mt04.retrait.date,
  dateRemplacement: mt04.remplacement.date,
  typeInstallation: {
    gabaritCode: mt04.typeInstallation.gabaritCode,
    nom: texte(mt04.typeInstallation.nom, "typeInstallation.nom"),
    type: texte(mt04.typeInstallation.type, "typeInstallation.type"),
  },
  donneesReference: {
    libelleCatalogue: texte(mt04.donneesReference.libelleCatalogue, "donneesReference.libelleCatalogue"),
    libelleValeur: texte(mt04.donneesReference.libelleValeur, "donneesReference.libelleValeur"),
    ordreValeur: mt04.donneesReference.ordreValeur,
  },
  attendus: {
    enVigueur: texte(mt04.attendus.enVigueur, "attendus.enVigueur"),
    horsVigueur: texte(mt04.attendus.horsVigueur, "attendus.horsVigueur"),
    valeurDejaUtilisee: texte(mt04.attendus.valeurDejaUtilisee, "attendus.valeurDejaUtilisee"),
    cibleRequise: texte(mt04.attendus.cibleRequise, "attendus.cibleRequise"),
    suspendue: texte(mt04.attendus.suspendue, "attendus.suspendue"),
    dejaSuspendue: texte(mt04.attendus.dejaSuspendue, "attendus.dejaSuspendue"),
  },
};

valeursAuGabarit(mt01.locataire.gabaritCode);
exiger(/^[a-z0-9][a-z0-9#-]{1,39}$/.test(mt01.locataire.gabaritCode), "locataire.gabaritCode conforme au code de tenant");
exiger(mt01.locataire.languesActives.includes("fr-CA"), "locataire.languesActives contient fr-CA");
exiger(mt01.motifSuspension.trim().length >= 10, "motifSuspension d'au moins 10 caractères");

export const MT01 = {
  tenantDemo: texte(mt01.tenantDemo, "tenantDemo"),
  locataire: {
    gabaritCode: mt01.locataire.gabaritCode,
    nom: texte(mt01.locataire.nom, "locataire.nom"),
    languesActives: mt01.locataire.languesActives,
    fuseauHoraire: texte(mt01.locataire.fuseauHoraire, "locataire.fuseauHoraire"),
    administrateurInitial: texte(mt01.locataire.administrateurInitial, "locataire.administrateurInitial"),
  },
  motifSuspension: mt01.motifSuspension,
};

valeursAuGabarit(mt07.role.gabaritCode);
valeursAuGabarit(mt07.utilisateur.gabaritSujet);
exiger(/^[a-z0-9][a-z0-9#-]{1,39}$/.test(mt07.role.gabaritCode), "role.gabaritCode conforme au code de rôle");

export const MT07 = {
  tenant: texte(mt07.tenant, "tenant"),
  role: { gabaritCode: mt07.role.gabaritCode, nom: texte(mt07.role.nom, "role.nom"),
    permission: texte(mt07.role.permission, "role.permission"),
    libellePermission: texte(mt07.role.libellePermission, "role.libellePermission") },
  utilisateur: { gabaritSujet: mt07.utilisateur.gabaritSujet, nomAffiche: texte(mt07.utilisateur.nomAffiche, "utilisateur.nomAffiche") },
  attendus: { actif: texte(mt07.attendus.actif, "attendus.actif"), toutLeTenant: texte(mt07.attendus.toutLeTenant, "attendus.toutLeTenant") },
};

valeursAuGabarit(st69.role.gabaritCode);
valeursAuGabarit(st69.utilisateur.gabaritSujet);
exiger(/^[a-z0-9][a-z0-9#-]{1,39}$/.test(st69.role.gabaritCode), "st69 role.gabaritCode conforme au code de rôle");
exiger(st69.role.permissionInitiale !== st69.role.permissionAjoutee, "st69 : permissions initiale et ajoutée distinctes");
export const ST69 = {
  tenant: texte(st69.tenant, "st69.tenant"),
  role: { gabaritCode: st69.role.gabaritCode, gabaritNom: texte(st69.role.gabaritNom, "st69.role.gabaritNom"),
    permissionInitiale: texte(st69.role.permissionInitiale, "st69.role.permissionInitiale"),
    libellePermissionInitiale: texte(st69.role.libellePermissionInitiale, "st69.role.libellePermissionInitiale"),
    permissionAjoutee: texte(st69.role.permissionAjoutee, "st69.role.permissionAjoutee"),
    libellePermissionAjoutee: texte(st69.role.libellePermissionAjoutee, "st69.role.libellePermissionAjoutee") },
  utilisateur: { gabaritSujet: st69.utilisateur.gabaritSujet, nomAffiche: texte(st69.utilisateur.nomAffiche, "st69.utilisateur.nomAffiche") },
  attendus: { etendueApresModification: texte(st69.attendus.etendueApresModification, "st69.attendus.etendueApresModification"),
    encoreAttribue: texte(st69.attendus.encoreAttribue, "st69.attendus.encoreAttribue"),
    fonctionnalitePatients: texte(st69.attendus.fonctionnalitePatients, "st69.attendus.fonctionnalitePatients") },
} as const;

export interface GabaritHl7 { readonly evenement: string; readonly segments: readonly string[] }

function gabaritHl7(gabarit: GabaritHl7, nom: string): GabaritHl7 {
  exiger(/^A\d{2}$/.test(gabarit.evenement), `messages.${nom}.evenement : événement ADT`);
  exiger(gabarit.segments[0]?.startsWith("MSH|") === true && gabarit.segments[0].includes(`ADT^${gabarit.evenement}|{controle}|`),
    `messages.${nom} : MSH en tête, ADT^${gabarit.evenement} et {controle} en MSH-10`);
  exiger(gabarit.segments.some((segment) => segment.startsWith("PV1|") && segment.split("|")[19] === "{visite}"),
    `messages.${nom} : {visite} en PV1-19`);
  return gabarit;
}

structure(st01.installation, "installation");
structure(st01.connecteur, "connecteur");
valeursAuGabarit(st01.patient.gabaritDossier);
valeursAuGabarit(st01.visite.gabaritNumero);
exiger(/^\d{8}$/.test(st01.patient.naissance), "patient.naissance au format HL7 AAAAMMJJ");

/** ST-01 — messages ADT HL7 v2 fictifs, à compléter au tir ({controle}, {dossier}, {visite}, {unite}…). */
export const ST01 = {
  tenant: texte(st01.tenant, "tenant"),
  installation: st01.installation,
  unite: { code: texte(st01.unite.code, "unite.code"), nom: texte(st01.unite.nom, "unite.nom") },
  connecteur: { ...st01.connecteur, systemeSource: texte(st01.connecteur.systemeSource, "connecteur.systemeSource"),
    typeDossier: texte(st01.connecteur.typeDossier, "connecteur.typeDossier"),
    typeProvincial: texte(st01.connecteur.typeProvincial, "connecteur.typeProvincial") },
  patient: st01.patient,
  visite: st01.visite,
  admission: gabaritHl7(st01.messages.admission, "admission"),
  sortie: gabaritHl7(st01.messages.sortie, "sortie"),
  uniteInconnue: texte(st01.uniteInconnue, "uniteInconnue"),
  attendus: { traite: texte(st01.attendus.traite, "attendus.traite"),
    motifUniteInconnue: texte(st01.attendus.motifUniteInconnue, "attendus.motifUniteInconnue"),
    actif: texte(st01.attendus.actif, "attendus.actif") },
};

structure(st01bis.installation, "installation");
structure(st01bis.connecteur, "connecteur");
valeursAuGabarit(st01bis.patient.gabaritDossier);
valeursAuGabarit(st01bis.resultat.gabaritIdentifiant);
exiger(st01bis.message.segments[0]?.includes("ORU^R01|{controle}|") === true, "message : ORU^R01 et {controle} en MSH-10");
exiger(st01bis.message.segments.some((segment) => segment.startsWith("OBR|") && segment.split("|")[3] === "{identifiant}^SIL"
  && segment.split("|")[15] === "{specimen}" && segment.split("|")[25] === "{statut}"),
"message : {identifiant} en OBR-3, {specimen} en OBR-15, {statut} en OBR-25");
exiger(st01bis.message.segments.some((segment) => segment.startsWith(`OBX|1|CWE|${st01bis.codeObservation}^`)),
  "message : OBX portant le code d'observation d'organisme");

/** ST-01 bis — catalogues fixes du tenant de démonstration (désignation commune à toutes les largeurs) et ORU^R01 fictif. */
export const ST01BIS = {
  ...st01bis,
  tenant: texte(st01bis.tenant, "tenant"),
  connecteur: { ...st01bis.connecteur, systemeSource: texte(st01bis.connecteur.systemeSource, "connecteur.systemeSource") },
  message: { evenement: "R01", segments: st01bis.message.segments } satisfies GabaritHl7,
  attendus: { ...st01bis.attendus, motifOrganismeAbsent: texte(st01bis.attendus.motifOrganismeAbsent, "attendus.motifOrganismeAbsent") },
};

structure(st04.installations.hull, "installations.hull");
structure(st04.installations.gatineau, "installations.gatineau");
structure(st04.connecteur, "connecteur");
valeursAuGabarit(st04.patient.gabaritDossier);
valeursAuGabarit(st04.patient.gabaritNam);
valeursAuGabarit(st04.visite.gabaritNumero);
exiger(Object.values(st04.moments).every((moment) => /^\d{12}$/.test(moment)), "moments au format HL7 AAAAMMJJHHMM");

/** ST-04 — parcours régional (deux installations, A12) et précautions sur des catalogues fixes du tenant de démonstration. */
export const ST04 = {
  ...st04,
  tenant: texte(st04.tenant, "tenant"),
  admission: gabaritHl7(st04.messages.admission, "admission"),
  transfert: gabaritHl7(st04.messages.transfert, "transfert"),
  annulationTransfert: gabaritHl7(st04.messages.annulationTransfert, "annulationTransfert"),
  sortie: gabaritHl7(st04.messages.sortie, "sortie"),
  attendus: { ...st04.attendus, motifLeveeRequis: texte(st04.attendus.motifLeveeRequis, "attendus.motifLeveeRequis") },
};

structure(st03.installation, "installation");
valeursAuGabarit(st03.definition.gabaritCode);
valeursAuGabarit(st03.patient.gabaritDossier);
valeursAuGabarit(st03.visite.gabaritNumero);
exiger(st03.messages.resultat.some((segment) => segment.startsWith("OBR|") && segment.split("|")[7] === "{prelevement}"),
  "messages.resultat : {prelevement} en OBR-7");

/** ST-03 — définition rédigée dans l'interface, publiée par un second sujet, puis un ORU évalué à sa réception. */
export const ST03 = {
  ...st03,
  tenant: texte(st03.tenant, "tenant"),
  approbateur: texte(st03.approbateur, "approbateur"),
  admission: gabaritHl7(st03.messages.admission, "admission"),
  resultat: { evenement: "R01", segments: st03.messages.resultat } satisfies GabaritHl7,
};

structureFixe(st02.installation, "installation");
valeursAuGabarit(st02.patient.gabaritNam);
exiger(/^\d{4}-\d{2}-\d{2}$/.test(st02.patient.dateNaissance), "patient.dateNaissance au format AAAA-MM-JJ");
exiger(Number.isInteger(st02.joursAvantDebut) && st02.joursAvantDebut >= 1, "joursAvantDebut : entier ≥ 1 (début jamais futur)");
exiger(new Set(Object.values(st02.etats).map((etat) => etat.code)).size === 3, "trois états distincts");

/** ST-02 — workflow configuré dans l'interface, cas déclaré et corrigé dans la fiche, puis décidé au registre. */
export const ST02 = {
  ...st02,
  tenant: texte(st02.tenant, "tenant"),
  attendus: { ...st02.attendus, versionPerimee: texte(st02.attendus.versionPerimee, "attendus.versionPerimee") },
};

structureFixe(st05.installation, "installation");
exiger(/^\d{4}-\d{2}-\d{2}$/.test(st05.portage.debut), "portage.debut au format AAAA-MM-JJ");
exiger(st05.portage.debut < `${st04.moments.transfert.slice(0, 4)}-${st04.moments.transfert.slice(4, 6)}-${st04.moments.transfert.slice(6, 8)}`,
  "le portage commence avant le transfert de ST-04 (sinon aucune alerte)");

/** ST-05 — portage déclaré dans la fiche, transfert ADT (gabarits de ST-04) rejoué, alerte unique accusée dans la file. */
export const ST05 = { ...st05, tenant: texte(st05.tenant, "tenant") };

structureFixe(st13bis.installation, "installation");
exiger(st13bis.admission.segments.some((segment) => segment.startsWith("PID|") && segment.endsWith("|{sexe}")), "admission : PID-8 = {sexe}");
exiger(st13bis.sexes.traduit !== st13bis.sexes.sansCorrespondance, "sexes : un code traduit et un code sans correspondance distincts");

/** ST-13 bis — sexe transmis par PID-8 : traduit par la correspondance CLINIBASE du tenant, ou message en exception. */
export const ST13BIS = { ...st13bis, tenant: texte(st13bis.tenant, "tenant"), admission: gabaritHl7(st13bis.admission, "admission") };

exiger(st14.utilisatrice.identifiant !== st14.refus.identifiant, "st14 : l'utilisatrice refusée est distincte (le verrouillage d'un compte ne gêne pas l'autre)");
exiger(Object.values(st14.fournisseur).every((selecteur) => selecteur.startsWith("#")), "st14 : sélecteurs d'identifiant de la page du fournisseur");
exiger(st14.defi.termine.length === 2 && st14.defi.refusSansReponse.length === 2,
  "st14 : messages du défi anti-robot en français et en anglais (la langue de la page suit le navigateur)");
exiger([...Object.values(st14.secondFacteur.enrolement), ...Object.values(st14.secondFacteur.connexion)].every((selecteur) => selecteur.startsWith("#")),
  "st14 : sélecteurs d'identifiant des pages du second facteur (ST-73)");

/** ST-14 — connexion par le compte de l'organisation : Keycloak de la pile, fédéré à l'annuaire LDAP fictif (ADR 0026). */
export const ST14 = { ...st14, utilisatrice: { identifiant: texte(st14.utilisatrice.identifiant, "utilisatrice.identifiant"),
  motDePasse: texte(st14.utilisatrice.motDePasse, "utilisatrice.motDePasse") },
  /** ST-73 — l'administration de Keycloak n'est pas publiée par nginx : adresse directe, celle du conteneur dans la pile E2E. */
  administrationOidc: { ...st14.secondFacteur.administration,
    adresse: process.env["PCI_E2E_OIDC"] ?? st14.secondFacteur.administration.adresseParDefaut,
    /** Valeur par défaut : celle de la pile locale (docker-compose.yml) ; un autre palier fournit la sienne, jamais versionnée. */
    motDePasse: process.env["PCI_E2E_OIDC_MDP"] ?? st14.secondFacteur.administration.motDePasse } };

structureFixe(st16.installation, "installation");
exiger(st16.admission.segments.some((segment) => segment.startsWith("PV2|")) && st16.admission.segments.some((segment) => segment.startsWith("DG1|")),
  "st16 : admission enrichie (PV2 et DG1)");

/** ST-16 a — séjour enrichi reçu par ADT (médecin, spécialité, raison, diagnostic), traduit par les correspondances de démonstration. */
export const ST16 = { ...st16, tenant: texte(st16.tenant, "tenant"), admission: gabaritHl7(st16.admission, "admission") };

structureFixe(st16b.installation, "installation");
exiger(st16b.exercice.periodesNonContigues.length === 2, "st16-taux-ventiles : deux périodes non contiguës (CA-8)");
exiger(/^\d{4}-\d{2}-\d{2}$/.test(st16b.exercice.premierJour), "st16-taux-ventiles : premier jour ISO");

export const ST16B = { ...st16b, tenant: texte(st16b.tenant, "tenant") };

exiger(/^\d{4}-\d{2}-\d{2}$/.test(st27.exercice.premierJour), "st27-ventilation-par-periode : premier jour ISO");
exiger(st27.attendus.colonneDerniere.endsWith("13"), "st27-ventilation-par-periode : 13 périodes de 4 semaines");
export const ST27 = { ...st27, tenant: texte(st27.tenant, "tenant") };

structureFixe(st36b.installation, "installation");
structureFixe(st36b.installation.unite, "installation.unite");
exiger(/^\d{1,3}(, \d{1,3})*$/.test(st36b.tranches), "st36b-axes-ventilation : âges de début séparés par des virgules");
/** ST-36 b — unité, clientèle de l'unité et tranches d'âge du tenant de démonstration. */
export const ST36B = { ...st36b, tenant: texte(st36b.tenant, "tenant") };

structureFixe(st17.installation, "installation");
exiger(/^\d{12}$/.test(st17.moments.admissionIndex) && st17.moments.admissionIndex < st17.moments.admissionContact
  && st17.moments.admissionContact < st17.moments.transfertContact, "moments AAAAMMJJHHMM ordonnés : index, contact, transfert");
exiger(/^\d{4}-\d{2}-\d{2}$/.test(st17.periode.debut) && st17.periode.debut <= st17.periode.fin, "periode : dates AAAA-MM-JJ ordonnées");
exiger(st17.periode.debut <= `${st17.moments.admissionContact.slice(0, 4)}-${st17.moments.admissionContact.slice(4, 6)}-${
  st17.moments.admissionContact.slice(6, 8)}`, "la période couvre l'admission du contact");
exiger(/^\d+$/.test(st17.seuilHeures) && Number(st17.seuilHeures) >= 1 && Number(st17.seuilHeures) <= 720, "seuilHeures de 1 à 720");

/** ST-17 — deux patients admis dans la même unité ; contact recherché, mis sous suivi, alerté au transfert ; seuil d'acquisition. */
export const ST17 = { ...st17, tenant: texte(st17.tenant, "tenant") };

st06.milieux.forEach((milieu) => { structureFixe(milieu.installation, "installation"); });
exiger(st06.milieux.length >= 2, "st06-eclosions : un milieu de courte durée et un milieu de vie (EF-005)");
valeursAuGabarit(st06.patient.gabaritNam);
valeursAuGabarit(st06.gabaritNumero);
exiger(/^[A-Za-z0-9._-]{1,30}$/.test(st06.gabaritNumero.replace(/#/g, "0")), "gabaritNumero : 1 à 30 lettres, chiffres, . _ -");
exiger(st06.regle.seuil >= 2 && st06.regle.seuil <= 50 && st06.regle.fenetreJours >= 1 && st06.regle.fenetreJours <= 14,
  "regle : seuil 2 à 50, fenêtre 1 à 14 jours");
exiger(st06.joursAvantDebutEclosion > st06.joursAvantCloture && st06.joursAvantCloture >= 1,
  "la clôture refusée tombe après le début de l'éclosion et avant le cas du jour (CA-3)");

structureFixe(st03bis.installation, "installation");
exiger(st03bis.exposition.debut < st03bis.exposition.fin, "exposition : début avant la fin");
exiger(st03bis.periode.debut <= st03bis.exposition.debut.slice(0, 10) && st03bis.exposition.fin.slice(0, 10) <= st03bis.periode.fin,
  "la période des dénominateurs couvre l'exposition");

/** ST-03 bis — paramétrage des expositions, déclaration et retrait dans la fiche, dénominateurs de la période. */
export const ST03BIS = { ...st03bis, tenant: texte(st03bis.tenant, "tenant") };

structureFixe(st08.installation, "installation");
valeursAuGabarit(st08.patient.gabaritNam);
valeursAuGabarit(st08.indicateur.gabaritCode);
exiger(/^[a-z0-9-]{1,40}$/.test(st08.indicateur.gabaritCode.replace(/#/g, "0")), "indicateur : code de 1 à 40 minuscules, chiffres, -");
exiger(st08.joursAvantCas >= 1 && st08.joursAvantCas < st08.joursPeriode && st08.joursPeriode <= 365,
  "le cas tombe dans la période analysée (au plus 366 jours)");
exiger(st08.joursAvantAdmission >= 1 && st08.joursAvantAdmission < st08.joursPeriode,
  "l'admission ADT tombe dans la période analysée (patients-jours non nuls)");
exiger(["CSV", "XLSX", "DOCX", "PPTX"].includes(st08.export.format), "export : format CSV, XLSX, DOCX ou PPTX");

/** ST-08 — indicateur créé et révisé, taux avec sa définition, courbe, exports dé-identifié et nominatif motivé. */
export const ST08 = { ...st08, tenant: texte(st08.tenant, "tenant") };

valeursAuGabarit(mt05.valeur.gabaritCode);
exiger(/^[a-z][a-z-]*\.[a-z][a-z-]*$/.test(mt05.famille), "famille : « module.famille »");
exiger(mt05.attendus.domaine.startsWith(`${mt05.famille}.`), "le domaine attendu appartient à la famille filtrée");

/** MT-05 — journal de configuration : modification journalisée, versions, intégrité, export de preuve. */
export const MT05 = { ...mt05, tenant: texte(mt05.tenant, "tenant") };

exiger(new Set(mt06.composition).size === mt06.composition.length && mt06.composition.length >= 1 && mt06.composition.length <= 12,
  "composition : 1 à 12 indicateurs sans doublon");

/** MT-06 a — tableau de bord composé par le tenant, menus filtrés par les permissions. */
export const MT06 = { ...mt06, tenant: texte(mt06.tenant, "tenant") };

structureFixe(mt06b.installation, "installation");
valeursAuGabarit(mt06b.patient.gabaritNam);
valeursAuGabarit(mt06b.formulaire.gabaritCode);
exiger(/^[a-z0-9-]{1,40}$/.test(mt06b.formulaire.gabaritCode.replace(/#/g, "0")), "formulaire : code de 1 à 40 minuscules, chiffres, -");

/** MT-06 b — formulaire publié par une autre personne, événement saisi dans la fiche, publication refusée à l'auteur. */
export const MT06B = { ...mt06b, tenant: texte(mt06b.tenant, "tenant") };

exiger(Object.values(mt08.destinataires).every((adresses) => adresses.length >= 1 && adresses.length <= 20
  && adresses.every((adresse) => /^[^\s@]+@[^\s@]+\.[a-z]{2,}$/.test(adresse))), "destinataires : 1 à 20 adresses courriel valides par type");
exiger(Object.keys(mt08.destinataires).every((type) => type in mt08.libelles), "libellé de chaque type désigné");

/** MT-08 a — destinataires désignés dans l'interface, notification préparée à la mise en exception d'un message HL7 fictif. */
export const MT08 = { ...mt08, tenant: texte(mt08.tenant, "tenant"),
  premierDestinataire: texte(mt08.destinataires.MESSAGE_EN_EXCEPTION[0], "destinataires.MESSAGE_EN_EXCEPTION[0]") };

exiger(Object.values(mt08b.durees).every((jours) => /^\d+$/.test(jours) && Number(jours) >= 30 && Number(jours) <= 3650),
  "durees : nombres entiers de jours dans les bornes de la plateforme");
exiger(Object.keys({ ...mt08b.durees, ...mt08b.horsBornes }).every((categorie) => categorie in mt08b.libelles), "libellé de chaque catégorie");

/** MT-08 b — durée de conservation fixée dans l'interface ; durée hors bornes refusée sur son champ. */
export const MT08B = { ...mt08b, tenant: texte(mt08b.tenant, "tenant"),
  duree: texte(mt08b.durees.NOTIFICATIONS, "durees.NOTIFICATIONS"), horsBornesConsultations: texte(mt08b.horsBornes.CONSULTATIONS_SENSIBLES,
    "horsBornes.CONSULTATIONS_SENSIBLES") };

exiger(mt08c.categorie.trim() !== "", "mt08c-archivage : catégorie protégée");

export const MT08C = { ...mt08c, tenant: texte(mt08c.tenant, "tenant") };

exiger(/^https:\/\/[^\s/]+/.test(mt11.ajout.lienValide) && !mt11.ajout.lienInvalide.startsWith("https://")
  && !mt11.ajout.lienInvalide.startsWith("/"), "mt11-aide : un lien sûr et un lien refusé (https:// ou chemin interne)");
exiger(mt11.ecranConsigne.toLocaleLowerCase().includes(mt11.recherche), "mt11-aide : la recherche retrouve l'écran de la consigne");

const ECRANS_MT11 = [...Object.values(mt11.ajout.parLargeur), mt11.ajout.refus];
exiger(new Set(ECRANS_MT11.map((ecran) => ecran.cle)).size === ECRANS_MT11.length,
  "mt11-aide : un écran distinct par largeur et pour le refus (les largeurs tournent en parallèle)");

/** MT-11 — aide contextuelle de l'écran (consigne de démonstration), index des aides, complément ajouté par l'organisation. */
export const MT11 = { ...mt11, tenant: texte(mt11.tenant, "tenant") };

/** Écran du complément ajouté par la largeur (projet Playwright) en cours : aucune autre largeur n'y touche. */
export function ecranAjoutMt11(projet: string): { readonly cle: string; readonly ecran: string } {
  const ecran = (mt11.ajout.parLargeur as Readonly<Record<string, { cle: string; ecran: string } | undefined>>)[projet];
  exiger(ecran !== undefined, `mt11-aide : aucun écran d'ajout pour ${projet}`);
  return ecran as { cle: string; ecran: string };
}

exiger(mt09.motifTropCourt.trim().length < 5 && mt09.gabaritMotif.length >= 5 && mt09.gabaritMotif.includes("#"),
  "motifs : un trop court, un gabarit valide et unique");

/** MT-09 a — export complet demandé dans l'interface, archive téléchargée, demande consignée au registre. */
export const MT09 = { ...mt09, tenant: texte(mt09.tenant, "tenant") };

exiger(mt09b.demandeur !== mt09b.approbateur, "demandeur et approbateur distincts (double validation)");
exiger(mt09b.motifDestruction.trim().length >= 10 && mt09b.motifSuspension.trim().length >= 10, "motifs de 10 caractères au moins");

/** MT-09 b — tenant fictif inscrit, suspendu, détruit après double validation, attesté (API ; écran avec MT-01 bis). */
export const MT09B = mt09b;

exiger(mt09c.periodeInversee.fin < mt09c.periodeInversee.debut, "période inversée : fin antérieure au début");

/** MT-09 c — isolement vérifié, journal des consultations filtré, dossier de preuves téléchargé. */
export const MT09C = { ...mt09c, tenant: texte(mt09c.tenant, "tenant") };

exiger(mt01bis.demandeur !== mt01bis.approbateur, "console : demandeur et approbateur distincts");
exiger(mt01bis.motifSuspension.length >= 10 && mt01bis.motifDestruction.length >= 10, "console : motifs de 10 caractères au moins");

/** MT-01 bis — console de la plateforme dans l'interface : inscription, suspension, destruction à deux personnes. */
export const MT01BIS = mt01bis;

exiger(st12a.demasquages > Number(st12a.seuil), "ST-12 a : plus de démasquages que le seuil, pour franchir le seuil");

/** ST-12 a — seuil fixé dans l'interface, démasquages répétés par l'API, événement ouvert au registre et sa fiche. */
export const ST12A = { ...st12a, tenant: texte(st12a.tenant, "tenant") };

exiger(/^\d{4}-\d{2}-\d{2}$/.test(st07a.debut), "ST-07 a : date de début AAAA-MM-JJ");

/** ST-07 a — déclencheur désigné dans l'interface ; une décision dans l'état désigné prépare une transmission en attente. */
export const ST07A = { ...st07a, tenant: texte(st07a.tenant, "tenant") };

exiger(/^\d{4}-\d{2}-\d{2}$/.test(st76.debut), "ST-76 : date de début AAAA-MM-JJ");
exiger(st76.tenant !== st07a.tenant, "ST-76 : tenant distinct de ST-07 a (le mode manuel vaut pour tout le tenant)");
exiger(st76.attenteDistributionMs > 60_000, "ST-76 : attendre plus d'un cycle de distribution (une minute)");

/** ST-76 — déclarations SI-SPIN saisies à la main, sur le tenant voisin : le mode manuel ne perturbe aucune autre spécification. */
export const ST76 = { ...st76, tenant: texte(st76.tenant, "tenant") };

exiger(mt02ter.pageProtegee.startsWith("/") && !mt02ter.pageProtegee.startsWith("/connexion"), "MT-02 ter : page protégée interne");

/** MT-02 ter — aucune page sans session : connexion par un profil de démonstration, expiration, déconnexion. */
export const MT02TER = { ...mt02ter, profil: texte(mt02ter.profil, "profil") };

/** ST-06 — signal de regroupement, éclosion ouverte depuis le signal, cas rattaché, clôture refusée avant le dernier cas. */
export const ST06 = { ...st06, tenant: texte(st06.tenant, "tenant") };

/** Message HL7 du gabarit, champs remplacés ; segments séparés par CR (HL7 v2). */
export function messageHl7(gabarit: GabaritHl7, champs: Readonly<Record<string, string>>): string {
  return gabarit.segments.join("\r").replace(/\{(\w+)\}/g, (_tout, champ: string) => {
    const valeur = champs[champ];
    exiger(valeur !== undefined, `champ HL7 {${champ}} non fourni`);
    return valeur as string;
  });
}

exiger(st15.connecteur.code === "E2E-MLLP", "st15-mllp : le connecteur est celui de l'écouteur de la pile (docker-compose.yml)");

/** ST-15 — A01 envoyé en trame MLLP à l'écouteur de la pile, accusé AA, séjour créé ; écouteur visible dans l'écran Intégration. */
export const ST15 = { ...st15, tenant: texte(st15.tenant, "tenant"), admission: st15.admission as GabaritHl7 };

exiger(eft006.profils.demonstration !== eft006.profils.voisine, "eft006 : deux profils de connexion distincts (un même sujet, deux tenants)");
exiger(eft006.patient.gabaritNom.includes("Isolement") && /#/.test(eft006.patient.gabaritNam), "eft006 : gabarits du patient");

/** EFT-006 — un même utilisateur affecté à deux tenants ne voit, dans chacun, que les données de ce tenant (profils MT-02 ter). */
export const EFT006 = { ...eft006, tenant: texte(eft006.tenant, "tenant") };
exiger(eft007.tenant !== eft007.voisin, "eft007 : deux tenants distincts");
exiger(/#/.test(eft007.connecteur.gabaritCode) && eft007.connecteur.gabaritCode.length <= 30, "eft007 : code de connecteur unique, 30 caractères");
export const EFT007 = { ...eft007, tenant: texte(eft007.tenant, "tenant"), voisin: texte(eft007.voisin, "voisin") };

exiger(st18.joursAvantReadmission > 0 && st18.joursAvantReadmission < 30, "st18 : une réadmission dans les 30 jours");
exiger(st18.admissionProgrammee.segments.some((segment) => segment.startsWith("PV1|1|I|URG^^^E2E|E|")), "st18 : PV1-4 programmé (ST-33)");

/** ST-18 — taux de réadmission : un patient fictif sorti puis réadmis, reçu par ADT ; écran Réadmissions. */
export const ST18 = { ...st18, tenant: texte(st18.tenant, "tenant"), admission: { evenement: "A01", segments: st18.messages.admission } as GabaritHl7,
  sortie: { evenement: "A03", segments: st18.messages.sortie } as GabaritHl7,
  admissionProgrammee: { evenement: "A01", segments: st18.admissionProgrammee.segments } as GabaritHl7 };

structureFixe(st19.installation, "installation");
valeursAuGabarit(st19.patient.gabaritNam);
valeursAuGabarit(st19.formulaire.gabaritCode);
codesDistincts(Object.values(st19.issues), "st19 issues");
exiger(st19.anneeEvenements < new Date().getFullYear(), "st19 : événements d'une année révolue");

/** ST-19 — rapport des événements (A.4.12) : formulaire « complication DACD » publié, deux événements saisis, rapport réparti par issue. */
export const ST19 = { ...st19, tenant: texte(st19.tenant, "tenant") };

/* ---- Exigences fonctionnelles du devis (scénarios : docs/SQO-2627-034-L_Dossier_Analyse/04_roadmap/03_scenarios_e2e_exigences.md) ---- */

/** Codes tous distincts : un même code désignerait deux valeurs du catalogue partagé. */
function codesDistincts(valeurs: readonly { readonly code: string }[], champ: string): void {
  exiger(new Set(valeurs.map((valeur) => valeur.code)).size === valeurs.length, `${champ} : codes en double`);
}

exiger(ef002.programmes.length >= 8, "EF-002 : les huit programmes cités par le devis");
codesDistincts(ef002.programmes, "EF-002 programmes");
valeursAuGabarit(ef002.patient.gabaritNam);

/** EF-002 — chaque programme exigé par le devis est un programme du tenant auquel un cas peut être déclaré. */
export const EF002 = { ...ef002, tenant: texte(ef002.tenant, "tenant") };

exiger(ef003.procedures.length >= 4, "EF-003 : les quatre procédures de soins citées par le devis");
codesDistincts(ef003.procedures, "EF-003 procédures");
exiger(/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}$/.test(ef003.debut), "EF-003 : début AAAA-MM-JJThh:mm");

/** EF-003 — chaque procédure de soins à risque se déclare comme exposition du patient. */
export const EF003 = { ...ef003, tenant: texte(ef003.tenant, "tenant") };

exiger(["XLSX", "DOCX", "PPTX"].every((format) => ef009.formats.some((propose) => propose.format === format)),
  "EF-009 : Excel, Word et PowerPoint");

/** EF-009 — l'extraction est remise dans chaque format de la suite Microsoft. */
export const EF009 = { ...ef009, tenant: texte(ef009.tenant, "tenant") };

codesDistincts(ef012.systemes.map((systeme) => ({ code: systeme.systeme })), "EF-012 systèmes");
valeursAuGabarit(ef012.patient.gabaritDossier);

/** EF-012 — chaque système source ADT du devis alimente le parcours du patient. */
export const EF012 = { ...ef012, tenant: texte(ef012.tenant, "tenant"), admission: gabaritHl7(ef012.admission, "admission") };

exiger(ef014.acces.every((acces) => ["GET", "POST"].includes(acces.methode) && acces.chemin.startsWith("/api/v1/")),
  "EF-014 : accès GET ou POST vers l'API");

/** EF-014 — créer, modifier et valider selon les droits accordés : refus côté serveur hors du rôle. */
export const EF014 = { ...ef014, tenant: texte(ef014.tenant, "tenant") };

exiger(ef020.autreDateNaissance !== ef020.patient.dateNaissance, "EF-020 : une autre date de naissance");

/** EF-020 / EF-025 — recherche par nom et date de naissance (écran), par valeur exacte d'identifiant (API). */
export const EF020 = { ...ef020, tenant: texte(ef020.tenant, "tenant"), patient: ef020.patient as PatientGabarit };

/** EF-027 — un type d'identifiant de sensibilité élevée ne s'active qu'avec une justification (état du NAS de démonstration inchangé). */
export const EF027 = { ...ef027, tenant: texte(ef027.tenant, "tenant") };

valeursAuGabarit(mt10a.locataire.gabaritCode);
valeursAuGabarit(mt10a.role.gabaritCode);
exiger(mt10a.role.permissions.includes(mt10a.module.permission) && mt10a.role.permissions.includes(mt10a.moduleRequis.permission),
  "MT-10 a : le rôle porte les permissions du module et du module requis");
exiger(mt10a.operateur.permissions.every((permission) => permission.startsWith("plateforme.")), "MT-10 a : permissions de plateforme");

/** MT-10 a — modules activables par tenant depuis la console ; refus côté serveur d'un module désactivé. */
export const MT10A = mt10a;

valeursAuGabarit(st65.locataire.gabaritCode);
exiger(st65.operateur.permissions.every((permission) => permission.startsWith("plateforme.")), "ST-65 : permissions de plateforme");
exiger(st65.attendus.tableauModule.endsWith(st65.module.libelle), "ST-65 : le tableau du module porte son libellé");

/** ST-65 — vue d'ensemble de la console, gestion des modules par module, registre filtrable. */
export const ST65 = st65;

valeursAuGabarit(mt10b.locataire.gabaritCode);
valeursAuGabarit(mt10b.role.gabaritCode);
valeursAuGabarit(mt10b.offre.gabaritCode);
valeursAuGabarit(mt10b.offrePlafonnee.gabaritCode);
valeursAuGabarit(mt10b.nouvelUtilisateur.gabaritSujet);
exiger(mt10b.operateur.permissions.every((permission) => permission.startsWith("plateforme.")), "MT-10 b : permissions de plateforme");
exiger(mt10b.role.permissions.includes(mt10b.offre.optionnel.permission), "MT-10 b : le rôle porte la permission du module optionnel");
exiger(mt10b.offrePlafonnee.plafondLicences >= mt10b.offrePlafonnee.licencesIncluses, "MT-10 b : plafond au moins égal aux licences incluses");

/** MT-10 b — offres de la plateforme, attribution à un tenant, plafond de licences nommées. */
export const MT10B = mt10b;

valeursAuGabarit(mt10c.locataire.gabaritCode);
valeursAuGabarit(mt10c.offre.gabaritCode);
valeursAuGabarit(mt10c.taxe.gabaritCode);
exiger(/^\d{4}-\d{2}$/.test(mt10c.periode), "MT-10 c : période AAAA-MM");
exiger(mt10c.operateur.permissions.includes("plateforme.facturation.administrer"), "MT-10 c : permission de facturation");

/** MT-10 c — taxes, calcul, validation et export des préfactures. */
export const MT10C = mt10c;

exiger(st10.enveloppe.debut.startsWith("FHS") && st10.enveloppe.fin.startsWith("FTS"), "ST-10 : enveloppe de lot FHS/FTS");

/** ST-10 — lot de migration HL7 rejoué dans la réception courante (messages de ST-01). */
export const ST10 = st10;

/* ---- Scénarios E2E ajoutés le 22 novembre 2026 (e2e/scenarios/*.md) ---- */

valeursAuGabarit(ef025.patient.identifiants[0]?.gabaritValeur ?? "");

/** EF-025 — recherche par valeur exacte d'identifiant dans l'écran UI-31, valeur absente de l'URL. */
export const EF025 = { ...ef025, tenant: texte(ef025.tenant, "tenant"), patient: ef025.patient as PatientGabarit };

structureFixe(ef017.installations.hull, "installations.hull");
structureFixe(ef017.installations.gatineau, "installations.gatineau");
valeursAuGabarit(ef017.role.gabaritCode);
valeursAuGabarit(ef017.utilisatrice.gabaritSujet);
exiger(ef017.role.permissions.includes("surveillance.lire"), "EF-017 : le rôle lit les cas");

/** EF-017 — un rôle limité à une installation ne montre que les cas de cette installation. */
export const EF017 = { ...ef017, tenant: texte(ef017.tenant, "tenant"), patient: ef017.patient as PatientGabarit };

/** Programme SI-SPIN du jeu A.5.1 : valeur du catalogue des programmes, organisme et spécimen du laboratoire, observation reçue. */
export type ProgrammeSpin = (typeof a51.programmes)[number];

structureFixe(a51.installation, "installation");
codesDistincts(a51.programmes.map((programme) => programme.programme), "A.5.1 programmes");
exiger(a51.programmes.some((programme) => programme.observation.type === "ST"), "A.5.1 : un résultat textuel (A.1.2.8)");
exiger(a51.heuresAvantPrelevement > a51.heuresDelai, "A.5.1 : prélèvement après le délai nosocomial");
exiger(a51.nonConforme.valeur !== a51.programmes[0]?.observation.valeur, "A.5.1 : le résultat non conforme vise un autre organisme");

/** A.1.2.x, A.1.6, A.5.1, A.6.2 — une définition par programme, résultat textuel, résultat non conforme, pathogène émergent. */
export const A51 = { ...a51, tenant: texte(a51.tenant, "tenant"), admission: gabaritHl7(a51.messages.admission, "admission"),
  resultat: a51.messages.resultat as GabaritHl7 };

exiger(a74.programmeCompare.code !== st02.programme.code, "A.7.4 : deux programmes distincts");
exiger(a74.cas.premierJour.programme !== a74.cas.premierJour.compare, "A.7.4 : des comptes qui distinguent les deux courbes");

/** A.7.3 / A.7.4 — deux courbes comparées pas par pas. */
export const A74 = { ...a74, tenant: texte(a74.tenant, "tenant"), patient: a74.patient as PatientGabarit };

exiger(st35.installations.length === 2, "ST-35 : deux installations comparées");
exiger(st35.cas.jour.premiere !== st35.cas.jour.seconde, "ST-35 : des comptes qui distinguent les deux installations");
exiger(st35.cas.jour.premiere !== st35.cas.anneePrecedente.premiere, "ST-35 : des comptes qui distinguent les deux années");
exiger(st35.comparaisonEtendue.nombre > 6, "ST-72 : plus de six installations, au-delà des courbes superposables");
valeursAuGabarit(st35.patient.identifiants[0]?.gabaritValeur ?? "");

/** ST-35 — courbe superposée à l'année précédente, une courbe par installation sur la même période (réponse C-67). */
export const ST35 = { ...st35, tenant: texte(st35.tenant, "tenant"), patient: st35.patient as PatientGabarit };

valeursAuGabarit(a15.indicateur.gabaritCode);

/** A.1.5 / A.4.5 — taux ventilé par spécialité du séjour. */
export const A15 = { ...a15, tenant: texte(a15.tenant, "tenant") };

structureFixe(a410.installation, "installation");
valeursAuGabarit(a410.medecin.gabaritCode);
exiger(Number(a410.seuilJours) > 2 && Number(a410.seuilJours) < 9, "A.4.10 : un seuil entre les deux durées");

/** A.4.10 / A.7.2 — séjours filtrés par durée d'hospitalisation et par médecin traitant. */
export const A410 = { ...a410, tenant: texte(a410.tenant, "tenant"), admission: gabaritHl7(a410.messages.admission, "admission"),
  sortie: gabaritHl7(a410.messages.sortie, "sortie") };

valeursAuGabarit(a77.agent.gabaritCode);

/** A.7.7 — un nouvel agent ajouté au catalogue déclenche ses propres alertes. */
export const A77 = { ...a77, tenant: texte(a77.tenant, "tenant") };

exiger(st20.patients.aine.sexe !== st20.patients.jeune.sexe, "ST-20 : deux sexes distincts");
exiger(/^\d{12}$/.test(st20.admission), "ST-20 : admission AAAAMMJJhhmm");

/** ST-20 (A.7.2) — séjours filtrés et triés selon le sexe et l'âge à l'admission (ADT PID-7, PID-8). */
export const ST20 = { ...st20, tenant: texte(st20.tenant, "tenant"), admission: gabaritHl7(st20.messages.admission, "admission"),
  moment: st20.admission };

structureFixe(st21.installation, "installation");

/** ST-21 (A.1.7.3, A.4.7) — intervention avec son type de chirurgie (le chirurgien et sa ventilation : ST-37). */
export const ST21 = { ...st21, tenant: texte(st21.tenant, "tenant"), patient: st21.patient as PatientGabarit };

structureFixe(st37.installation, "installation");
valeursAuGabarit(st37.chirurgiens.frequent.gabaritCode);
valeursAuGabarit(st37.chirurgiens.rare.gabaritCode);
valeursAuGabarit(st37.indicateur.gabaritCode);
exiger(st37.chirurgiens.frequent.nom !== st37.chirurgiens.rare.nom, "ST-37 : deux chirurgiens de noms distincts");
exiger(st37.debutCas > st37.interventions.rare.slice(0, 10), "ST-37 : le cas suit l'intervention");

/**
 * ST-37 (C-71 ; A.1.7.3, A.4.7 ; ADR 0046) — chirurgien choisi dans le catalogue désigné par le tenant, nommé par sa valeur ; taux d'ISO
 * ventilé par chirurgien.
 */
export const ST37 = { ...st37, tenant: texte(st37.tenant, "tenant"), patient: st37.patient as PatientGabarit };

structureFixe(st38b.installation, "installation");
structureFixe(st38b.connecteur, "connecteur");
valeursAuGabarit(st38b.patient.gabaritDossier);
valeursAuGabarit(st38b.patient.gabaritNam);
valeursAuGabarit(st38b.visite.gabaritNumero);
exiger(Object.values(st38b.moments).every((moment) => /^\d{12}$/.test(moment)), "ST-38 b : moments au format HL7 AAAAMMJJHHMM");
exiger(st38b.moments.admissionAbsorbe < st38b.moments.fusion && st38b.moments.admissionSurvivant < st38b.moments.fusion,
  "ST-38 b : la fusion suit les deux admissions");
exiger(st38b.defusion.motif.trim().length > 0, "ST-38 : motif de défusion non vide");
exiger(st38b.messages.fusion.evenement === "A40" && st38b.messages.fusion.segments.some((segment) => segment.startsWith("MRG|{dossierAbsorbe}")),
  "ST-38 b : fusion A40, dossier absorbé en MRG-1");

/**
 * ST-38 b (réponse 76 ; ADR 0047) — vue consolidée : deux dossiers admis par l'ADT, réunis par une fusion A40 ; la fiche du survivant
 * présente le séjour du dossier absorbé avec la mention de son dossier d'origine.
 */
export const ST38B = {
  ...st38b,
  tenant: texte(st38b.tenant, "tenant"),
  admission: gabaritHl7(st38b.messages.admission, "admission"),
  fusion: st38b.messages.fusion satisfies GabaritHl7,
};

structureFixe(st22.installation, "installation");
valeursAuGabarit(st22.installationRapport.gabaritCode);
valeursAuGabarit(st22.deces.gabaritCause);
exiger(st22.debutCas >= st22.periode.debut && st22.debutCas <= st22.deces.date, "ST-22 : le cas précède le décès dans la période");

exiger(st22.adt.messages.sortieDecede[1]?.split("|")[30] === "Y", "ST-34 : PID-30 = Y dans la sortie du patient décédé");
exiger(st22.adt.messages.sortieDecede[1]?.split("|")[29] === "{moment}", "ST-34 : PID-29 porte le moment du décès");

/**
 * ST-22 (A.4.6, A.4.8) — décès déclaré dans la fiche ; rapport de mortalité avec cause, statut de porteur et diagnostic. ST-34 : décès
 * reçu de l'ADT (PID-29, PID-30), complété dans la fiche.
 */
export const ST22 = { ...st22, tenant: texte(st22.tenant, "tenant"), patient: st22.patient as PatientGabarit,
  adt: { ...st22.adt, admission: gabaritHl7({ evenement: "A01", segments: st22.adt.messages.admission }, "admission"),
    sortieDecede: gabaritHl7({ evenement: "A03", segments: st22.adt.messages.sortieDecede }, "sortieDecede") } };

/** ST-23 (A.4.12) — formulaire désigné et notification préparée à la saisie. */
export const ST23 = { ...st23, tenant: texte(st23.tenant, "tenant") };

valeursAuGabarit(st41.avis.gabaritMessage);
exiger(st41.operateur.permissions.every((permission) => permission.startsWith("plateforme.")), "ST-41 : permissions de plateforme");
exiger(st41.delais.annonceJours >= 2 && st41.delais.retraitJours > st41.delais.annonceJours, "ST-41 : préavis d'au moins 24 heures");
exiger(st41.avis.dureeHeures > 0, "ST-41 : la fin suit le début");
exiger(st41.delais.finPreavisInsuffisant > st41.delais.preavisInsuffisant, "ST-41 : la fin suit le début (préavis insuffisant)");

/** ST-41 (X-7.6, B.13) — avis d'arrêt planifié publié par l'éditeur, bandeau des tenants visés, retrait. */
export const ST41 = { ...st41, tenant: texte(st41.tenant, "tenant") };

const DATE_ISO = /^\d{4}-\d{2}-\d{2}$/;
exiger([st47.portages.actif.debut, st47.portages.anciennementLeve.debut, st47.portages.anciennementLeve.fin].every((date) =>
  DATE_ISO.test(date)), "ST-47 : dates au format AAAA-MM-JJ du gabarit");
exiger(st47.portages.anciennementLeve.fin < "2024-12-01", "ST-47 : la levée ancienne dépasse la profondeur de deux ans");
exiger(st47.dossierInconnu.startsWith("FICTIF-"), "ST-47 : identifiant inconnu manifestement fictif");
exiger(st47.entete === "identifiant,agent,debut,fin,motif_fin", "ST-47 : en-tête du gabarit publié");
exiger(DATE_ISO.test(st47.portee.depuis) && st47.portee.depuis < st47.portages.anciennementLeve.fin,
  "ST-52 : la date « depuis » précède la levée ancienne, qui devient reprise");
exiger(st47.portee.agentNonRetenu !== st47.agent.codeSource, "ST-52 : l'agent retenu diffère de celui du fichier");

/** ST-47 (B.7.18) — reprise des portages du système maison au gabarit : rapport sans valeur d'identifiant, relance sans doublon. */
export const ST47 = { ...st47, tenant: texte(st47.tenant, "tenant"), systemeSource: texte(st47.systemeSource, "systemeSource") };

const DATE_HEURE_GABARIT = /^\d{4}-\d{2}-\d{2} \d{2}:\d{2}$/;
exiger([st48.precautions.enCours.debut, st48.precautions.anciennementLevee.debut, st48.precautions.anciennementLevee.fin].every((date) =>
  DATE_HEURE_GABARIT.test(date)), "ST-48 : dates au format AAAA-MM-JJ HH:mm du gabarit");
exiger(st48.precautions.anciennementLevee.fin < "2024-12-01", "ST-48 : la levée ancienne dépasse la profondeur de deux ans");
exiger(st48.installationInconnue.startsWith("FICTIVE-"), "ST-48 : installation inconnue manifestement fictive");
exiger(st48.entete === "identifiant,installation,type,motif,debut,fin,motif_levee", "ST-48 : en-tête du gabarit publié");
exiger(Object.values(st48.codesSource).every((code) => code.endsWith("-E2E")), "ST-48 : codes source propres aux E2E");

/** ST-48 (B.7.18) — reprise des précautions du système maison au gabarit : installation inconnue rapportée, relance sans doublon. */
export const ST48 = { ...st48, tenant: texte(st48.tenant, "tenant"), systemeSource: texte(st48.systemeSource, "systemeSource") };

exiger(DATE_ISO.test(st49.cas.ancien.debut), "ST-49 : date au format AAAA-MM-JJ du gabarit");
exiger(st49.cas.ancien.debut < joursAvant(3 * 365), "ST-49 : le cas ancien dépasse la profondeur de deux ans, au jour du tir");
const JOURS_AVANT_RECENT = st49.cas.recent.joursAvantAujourdhui;
exiger(Number.isInteger(JOURS_AVANT_RECENT) && JOURS_AVANT_RECENT >= 1 && JOURS_AVANT_RECENT <= 365,
  "ST-49 : cas récent entre 1 et 365 jours avant le tir (dans la profondeur, jamais futur)");
exiger(st49.entete === "identifiant,installation,programme,etat,debut", "ST-49 : en-tête du gabarit publié");
exiger(Object.values(st49.codesSource).every((code) => code.endsWith("-E2E")), "ST-49 : codes source propres aux E2E");
exiger(st49.attendus.origine === `Repris de ${st49.systemeSource}`, "ST-49 : origine affichée à partir du système source");
valeursAuGabarit(st49.patient.gabaritNam);

/** ST-49 (B.7.18, ADR 0053) — reprise des cas du système maison au gabarit : cas repris dans son état, relance sans doublon. */
/** Le début du cas récent se calcule au jour du tir : la profondeur de deux ans est jugée sur l'horloge réelle de l'API. */
export const ST49 = { ...st49, tenant: texte(st49.tenant, "tenant"), systemeSource: texte(st49.systemeSource, "systemeSource"),
  cas: { recent: { debut: joursAvant(JOURS_AVANT_RECENT) }, ancien: st49.cas.ancien } };

const { recente: ECLOSION_RECENTE, ancienne: ECLOSION_ANCIENNE } = st50.eclosions;
exiger([ECLOSION_ANCIENNE.debut, ECLOSION_ANCIENNE.cloture].every((date) => DATE_ISO.test(date)), "ST-50 : dates au format AAAA-MM-JJ du gabarit");
exiger(ECLOSION_ANCIENNE.debut <= ECLOSION_ANCIENNE.cloture && ECLOSION_ANCIENNE.cloture < joursAvant(3 * 365),
  "ST-50 : l'éclosion ancienne est clôturée au-delà de la profondeur de deux ans, au jour du tir");
exiger(Number.isInteger(ECLOSION_RECENTE.joursAvantDebut) && Number.isInteger(ECLOSION_RECENTE.joursAvantCloture)
  && ECLOSION_RECENTE.joursAvantDebut > ECLOSION_RECENTE.joursAvantCloture && ECLOSION_RECENTE.joursAvantCloture >= 1
  && ECLOSION_RECENTE.joursAvantDebut <= 365, "ST-50 : éclosion récente clôturée après son début, dans la profondeur, jamais future");
exiger(st50.entete === "numero,installations,categorie,agent,mesures,debut,cloture", "ST-50 : en-tête du gabarit publié");
exiger(Object.values(st50.codesSource).every((code) => code.endsWith("-E2E")), "ST-50 : codes source propres aux E2E");
valeursAuGabarit(st50.gabaritNumero);
exiger(/^[A-Za-z0-9._-]{1,30}$/.test(st50.gabaritNumero.replace(/#/g, "0")), "ST-50 : numéro de 1 à 30 lettres, chiffres, . _ -");
exiger(st50.attendus.origine === `Reprise de ${st50.systemeSource}`, "ST-50 : origine affichée à partir du système source");

/**
 * ST-50 (B.7.18, ADR 0050) — reprise des éclosions du système maison au gabarit : éclosion historique d'origine « reprise », relance
 * sans doublon. Les dates de l'éclosion récente se calculent au jour du tir : la profondeur est jugée sur l'horloge réelle de l'API.
 */
export const ST50 = { ...st50, tenant: texte(st50.tenant, "tenant"), systemeSource: texte(st50.systemeSource, "systemeSource"),
  eclosions: { recente: { debut: joursAvant(ECLOSION_RECENTE.joursAvantDebut), cloture: joursAvant(ECLOSION_RECENTE.joursAvantCloture) },
    ancienne: ECLOSION_ANCIENNE } };

valeursAuGabarit(mt12a.locataire.gabaritCode);
valeursAuGabarit(mt12a.role.gabaritCode);
exiger(mt12a.operateur.permissions.every((permission) => permission.startsWith("plateforme.")), "MT-12 a : permissions de plateforme");
exiger(mt12a.rattachee.oid !== mt12a.sansCompte.oid, "MT-12 a : la personne rattachée et celle sans compte sont distinctes");
exiger(mt12a.repertoire.etendue.startsWith(`api://${mt12a.repertoire.audience}/`), "MT-12 a : l'étendue désigne l'API dont l'audience est attendue");

/** MT-12 a — fournisseur d'identité du tenant joué par le bac à sable Entra ID ; adresses selon le lieu d'exécution. */
export const MT12A = { ...mt12a, bacASable: { navigateur: process.env["PCI_E2E_ENTRA"] ?? "http://localhost:8096",
  api: process.env["PCI_E2E_ENTRA_API"] ?? "http://entra-bac-a-sable:8080" } };

/* ---- Refus et cas limites par exigence fonctionnelle (26 novembre 2026, e2e/scenarios/refus-par-exigence.md) ---- */

/** Demande refusée par le serveur : qui l'envoie (organisation, sujet), quoi (méthode, chemin, corps) et la réponse RFC 9457 attendue. */
export interface Refus {
  readonly exigence: string; readonly action: string; readonly organisation: "proprietaire" | "voisine"; readonly sujet: string;
  readonly methode: "GET" | "POST"; readonly chemin: string; readonly corps?: unknown; readonly statut: number;
  readonly attendu: Readonly<Record<string, unknown>>;
}

interface RefusBrut {
  readonly exigence: string; readonly action: string; readonly organisation: string; readonly sujet: string; readonly methode: string;
  readonly chemin: string; readonly corps?: unknown; readonly statut: number; readonly attendu: { readonly code?: string;
    readonly erreurs?: readonly { readonly champ: string; readonly code: string }[] };
}

const STATUTS_REFUS = [400, 403, 404, 409, 422];

/** Un refus 400 nomme ses champs fautifs ; un 403 est le refus de droit ; un 404 dit l'élément introuvable (jamais « interdit »). */
function attenduCoherent(refus: RefusBrut): boolean {
  const code = refus.attendu.code ?? "";
  if (refus.statut === 400) return (refus.attendu.erreurs?.length ?? 0) > 0 || code === "commun.requete.illisible";
  if (refus.statut === 403) return code === "commun.securite.acces-refuse";
  if (refus.statut === 404) return code.endsWith("introuvable");
  return code.length > 0;
}

function refusValides(liste: readonly RefusBrut[], jeu: string): readonly Refus[] {
  exiger(liste.length > 0, `${jeu} : au moins un refus`);
  exiger(new Set(liste.map((refus) => refus.action)).size === liste.length, `${jeu} : actions en double`);
  return liste.map((refus): Refus => {
    const champ = `${jeu} « ${refus.action} »`;
    exiger(/^EF-0\d{2}$/.test(refus.exigence), `${champ} : exigence EF-0nn`);
    exiger(["proprietaire", "voisine"].includes(refus.organisation), `${champ} : organisation proprietaire ou voisine`);
    exiger(["GET", "POST"].includes(refus.methode) && refus.chemin.startsWith("/api/v1/"), `${champ} : GET ou POST vers l'API`);
    exiger(STATUTS_REFUS.includes(refus.statut) && attenduCoherent(refus), `${champ} : statut et réponse attendue cohérents`);
    return { ...refus, organisation: refus.organisation as Refus["organisation"], methode: refus.methode as Refus["methode"],
      sujet: texte(refus.sujet, `${champ}.sujet`) };
  });
}

/** Organisation propriétaire des données et organisation voisine (isolation) d'un jeu de refus. */
function organisations(jeu: { readonly tenant: string; readonly tenantVoisin: string }) {
  exiger(jeu.tenant !== jeu.tenantVoisin, "deux organisations distinctes");
  return { proprietaire: texte(jeu.tenant, "tenant"), voisine: texte(jeu.tenantVoisin, "tenantVoisin") };
}

valeursAuGabarit(ef023.patient.identifiants[0]?.gabaritValeur ?? "");
valeursAuGabarit(ef023.motifObligatoire.patient.identifiants[0]?.gabaritValeur ?? "");
exiger(ef023.motifObligatoire.type.exigeMotifDemasquage, "EF-026 : le type du motif obligatoire l'exige");
exiger(ef023.ecran.motifCourt.length < 5, "EF-026 : motif plus court que le minimum de cinq caractères");

/** EF-023 à EF-027 — fiche patient, identifiants typés, recherche, démasquage motivé et type sensible : refus et limites. */
export const EF023 = { ...ef023, organisations: organisations(ef023), refus: refusValides(ef023.refus, "EF-023"),
  patient: ef023.patient as PatientGabarit,
  motifObligatoire: { ...ef023.motifObligatoire, patient: ef023.motifObligatoire.patient as PatientGabarit } };

/** EF-001, EF-002, EF-005, EF-019, EF-021 — cas, définitions et éclosions : refus et limites. */
export const EF001 = { ...ef001, organisations: organisations(ef001), refus: refusValides(ef001.refus, "EF-001") };

valeursAuGabarit(ef004.patient.identifiants[0]?.gabaritValeur ?? "");

/** EF-003, EF-004, EF-006 — expositions, précautions, séjours et portages du patient : refus et isolement. */
export const EF004 = { ...ef004, organisations: organisations(ef004), refus: refusValides(ef004.refus, "EF-004"),
  patient: ef004.patient as PatientGabarit };

/** EF-008, EF-009, EF-018 — rapports, extractions et journal : périodes invalides, droits. */
export const EF008 = { ...ef008, organisations: organisations(ef008), refus: refusValides(ef008.refus, "EF-008") };

/** EF-007, EF-012, EF-016 — structure, connecteurs et catalogues : refus et isolement. */
export const EF012R = { ...ef012r, organisations: organisations(ef012r), refus: refusValides(ef012r.refus, "EF-012") };

structureFixe(st44.installation, "installation");
structureFixe(st44.connecteur, "connecteur");
valeursAuGabarit(st44.patient.gabaritDossier);
valeursAuGabarit(st44.patient.gabaritNam);
valeursAuGabarit(st44.visite.gabaritNumero);
exiger(st44.admission.segments.some((segment) => segment.startsWith("PID|1||{dossier}")), "ST-44 : l'admission porte le dossier (PID-3)");
exiger(st44.refus.trim().length > 0 && st44.delaiDistributionMs >= 60_000, "ST-44 : motif de refus et délai d'au moins une distribution");
exiger(Object.values(st44.attendus).every((libelle) => libelle.trim().length > 0), "ST-44 : libellés attendus de la file des transmissions");

/**
 * ST-44 — décision de cas transmise au simulateur SI-SPIN (pile lancée avec le profil « simulateurs » et PCI_SI_SPIN_ADRESSE) ; le
 * simulateur se pilote par PCI_E2E_SIMULATEURS (absent : spécification ignorée, motif affiché).
 */
export const ST44 = { ...st44, tenant: texte(st44.tenant, "tenant"), admission: st44.admission as GabaritHl7,
  simulateurs: process.env["PCI_E2E_SIMULATEURS"] };

valeursAuGabarit(st45.cle.gabaritLibelle);
exiger(Number(st45.cle.joursValidite) >= 1 && Number(st45.cle.joursValidite) <= 90, "ST-45 : durée de 1 à 90 jours");
exiger(st45.flux.chemin.startsWith("/api/v1/analytique/flux/"), "ST-45 : le flux lu par la clé est un flux d'extraction");
exiger(!st45.flux.routeFermee.startsWith("/api/v1/analytique/flux/"), "ST-45 : la route fermée n'est pas un flux");
exiger(st45.flux.debut < st45.flux.fin, "ST-45 : la période du flux est ordonnée");

/** ST-45 (B.2.5, ADR 0049) : clé d'extraction, flux des cas lu en en-tête Bearer, route fermée à la clé. */
export const ST45 = { ...st45, tenant: texte(st45.tenant, "tenant") };

valeursAuGabarit(st31.locataire.gabaritCode);
valeursAuGabarit(st31.role.gabaritCode);
exiger(["surveillance.administrer", "referentiel.administrer", "laboratoire.administrer"].every((permission) =>
  st31.role.permissions.includes(permission)), "ST-31 : le rôle prépare les catalogues et importe le jeu de référence");

/**
 * ST-31 — tenant inscrit pour le test : aucune définition importée ; programmes et organismes désignés avec la seule valeur qui rend
 * complète la définition de référence la plus simple (colonisation ERV, programme BMR).
 */
export const ST31 = st31;

valeursAuGabarit(st51.gabaritClinique);
valeursAuGabarit(st51.gabaritRendezVous);
exiger(st51.messages.admission.some((segment) => segment.startsWith("PID|") && segment.endsWith(`|${st51.sexe.codeSource}`)), "ST-51 : PID-8 = code source du sexe");
exiger(st51.gabaritClinique.length <= 20, "ST-51 : clinique AIL-3.1 d'au plus 20 caractères");
exiger(st51.messages.rendezVous[0]?.includes("SIU^{evenement}|{controle}|") === true, "ST-51 : SIU^{evenement} et {controle} en MSH-10");
exiger(st51.messages.rendezVous.some((segment) => segment.startsWith("SCH||{rendezVous}^")), "ST-51 : identifiant du rendez-vous en SCH-2.1");

/**
 * ST-51 (D-101, ADR 0054) — rendez-vous eRDV en HL7 SIU d'un usager sous précautions : signalé parmi les porteurs attendus, retiré à
 * l'annulation (S15). Catalogues de précaution repris de ST-04.
 */
export const ST51 = { ...st51, tenant: texte(st51.tenant, "tenant"),
  admission: gabaritHl7({ evenement: "A01", segments: st51.messages.admission }, "admission"),
  rendezVous: { evenement: "SIU", segments: st51.messages.rendezVous } as GabaritHl7 };

for (const [nom, valeur] of Object.entries({ ...b111.reseau, ...b111.budgets })) {
  exiger(Number.isFinite(valeur) && valeur > 0, `B.11.1 : ${nom} est un nombre positif`);
}
exiger(b111.reseau.latenceMs > 100, "B.11.1 : la latence simulée dépasse 100 ms, comme l'exige le critère");
exiger(b111.ecrans.length > 0, "B.11.1 : au moins un écran parcouru");
exiger(b111.reseau.debitMbps <= 10, "B.11.1 : le débit simulé ne dépasse pas les 10 Mb/s du critère");
exiger(b111.breach.sansCompression.every((chemin) => chemin.startsWith("/api/") || chemin.startsWith("/oidc/")),
  "B.11.1, CA-3 : seules des routes de l'API ou du fournisseur d'identité sont exigées sans compression");
exiger(b111.breach.enTetesSecurite.length > 0, "B.11.1, CA-3 : en-têtes de sécurité attendus sur les ressources statiques");

/** B.11.1 (ST-56) — réseau étendu simulé (latence, débit), budgets de temps et de volume, écrans parcourus. */
export const B111 = { ...b111, breach: { ...b111.breach, tenant: texte(b111.breach.tenant, "breach.tenant") }, depart: { chemin: texte(b111.depart.chemin, "depart.chemin"), titre: texte(b111.depart.titre, "depart.titre") },
  ecrans: b111.ecrans.map((ecran) => ({ chemin: texte(ecran.chemin, "ecrans[].chemin"),
  titre: texte(ecran.titre, "ecrans[].titre") })) };

/** ST-61 : cas d'essai de la mesure des collisions — fragment HTML et constats attendus. */
exiger(mesureCollisions.cas.length > 0 && mesureCollisions.ecart > 0, "mesure-collisions : au moins un cas, écart positif");
export const MESURE_COLLISIONS = { ecart: mesureCollisions.ecart, cas: mesureCollisions.cas.map((cas) => ({ nom: texte(cas.nom, "cas[].nom"),
  html: texte(cas.html, "cas[].html"), constats: cas.constats.map((constat) => texte(constat, "cas[].constats[]")) })) };

/** Programme du jeu A.5.1 désigné par sa clé (EF-007, EF-019 : mêmes catalogues, installation et définition). */
function programmeA51(cle: string, jeu: string): ProgrammeSpin {
  const programme = a51.programmes.find((candidat) => candidat.cle === cle);
  exiger(programme !== undefined, `${jeu} : programme « ${cle} » absent du jeu A.5.1`);
  return programme as ProgrammeSpin;
}

codesDistincts(ef003actes.sources.map((source) => source.type), "EF-003 actes : types");
codesDistincts(ef003actes.sources.map((source) => source.connecteur), "EF-003 actes : connecteurs");
exiger(ef003actes.sources.every((source) => source.type.codeSource !== ef003actes.codeSansCorrespondance),
  "EF-003 actes : le code sans correspondance n'est le code d'aucune source");
exiger(ef003actes.messages.actes.some((segment) => segment.startsWith("PR1|1|CCI|{code}^")), "EF-003 actes : code de l'acte en PR1-3");
exiger(ef003actes.messages.actes[0]?.includes("BAR^P12|{controle}|") === true, "EF-003 actes : BAR^P12 et {controle} en MSH-10");
exiger(ef003actes.joursDepuisAdmission > ef003actes.joursDepuisActe, "EF-003 actes : l'acte suit l'admission");
valeursAuGabarit(ef003actes.patient.gabaritDossier);
structureFixe(ef003actes.installation, "installation");
ef003actes.sources.forEach((source) => { structureFixe(source.connecteur, "sources[].connecteur"); });

/** EF-003, EF-012 (ST-46) — actes BAR^P12 du bloc opératoire et de l'hémodialyse reçus en expositions de provenance « Interface ». */
export const EF003_ACTES = { ...ef003actes, tenant: texte(ef003actes.tenant, "tenant"),
  attendus: Object.fromEntries(Object.entries(ef003actes.attendus).map(([cle, valeur]) => [cle, texte(valeur, `attendus.${cle}`)])) as
    typeof ef003actes.attendus,
  admission: gabaritHl7({ evenement: "A01", segments: ef003actes.messages.admission }, "admission"),
  actes: { evenement: "P12", segments: ef003actes.messages.actes } as GabaritHl7 };

structureFixe(ef012consolide.installations.emettrice, "installations.emettrice");
structureFixe(ef012consolide.installations.designee, "installations.designee");
exiger(ef012consolide.installations.emettrice.code !== ef012consolide.installations.designee.code, "EF-012 consolidé : deux installations");
exiger(ef012consolide.messages.admission.some((segment) => segment.startsWith("PV1|1|I|{unite}^^^{etablissement}|")),
  "EF-012 consolidé : établissement en PV1-3.4");
valeursAuGabarit(ef012consolide.connecteur.gabaritCode);

/** EF-012 (ST-30) — flux d'admission consolidé : installation déterminée par PV1-3.4, code inconnu en exception, option absente ignorée. */
exiger(ef012consolide.attendus.systemeConsolide.startsWith(ef012consolide.connecteur.systemeSource),
  "EF-012 consolidé : la colonne nomme le système source");

export const EF012_CONSOLIDE = { ...ef012consolide, tenant: texte(ef012consolide.tenant, "tenant"),
  admission: gabaritHl7({ evenement: "A01", segments: ef012consolide.messages.admission }, "admission"),
  attendus: Object.fromEntries(Object.entries(ef012consolide.attendus).map(([cle, valeur]) => [cle, texte(valeur, `attendus.${cle}`)])) as
    typeof ef012consolide.attendus };

exiger(ef027activation.type.sensibilite === "ELEVEE", "EF-027 activation : type de sensibilité élevée");
exiger(ef027activation.justification.length >= 10 && ef027activation.justificationTropCourte.trim().length < 10,
  "EF-027 activation : justification d'au moins 10 caractères, l'autre trop courte");
exiger(/^[A-Z][A-Z0-9_-]*-$/.test(ef027activation.type.prefixeCode), "EF-027 activation : préfixe de code « ABC- » (suffixé du projet)");

/** EF-027 — type de sensibilité élevée fixe par projet, activé avec sa justification ; justification trop courte refusée sur son champ. */
export const EF027_ACTIVATION = { ...ef027activation, tenant: texte(ef027activation.tenant, "tenant"), attendus: {
  actif: texte(ef027activation.attendus.actif, "attendus.actif"), champ: texte(ef027activation.attendus.champ, "attendus.champ"),
  code: texte(ef027activation.attendus.code, "attendus.code") } };

exiger(/^\d{4}-\d{2}-\d{2}$/.test(ef019.effetFutur) && ef019.effetFutur > new Date().toISOString().slice(0, 10),
  "EF-019 : date d'effet AAAA-MM-JJ encore future (à repousser)");
exiger(ef019.attendus.publiee.endsWith(ef019.effetFutur), "EF-019 : l'état attendu nomme la date d'effet");
exiger(ef019.valeurObservation.startsWith(`${ef019.organisme.codeSource}^`), "EF-019 : l'observation porte l'organisme dédié");
exiger(ef019.organisme.code !== programmeA51(ef019.programme, "EF-019").organisme.code, "EF-019 : organisme dédié, distinct du jeu A.5.1");

/** Programme SARM du jeu A.5.1 sur l'organisme dédié d'EF-019 : ses résultats ne touchent que les définitions de ce jeu. */
const programmeEf019 = ((base: ProgrammeSpin): ProgrammeSpin => ({ ...base, organisme: ef019.organisme,
  observation: { ...base.observation, valeur: ef019.valeurObservation } }))(programmeA51(ef019.programme, "EF-019"));

/** EF-019, EFT-004 — brouillon simulé avant publication ; version publiée pour une date d'effet future, sans effet avant elle. */
export const EF019 = { ...ef019, tenant: texte(ef019.tenant, "tenant"), programme: programmeEf019,
  attendus: { publiee: texte(ef019.attendus.publiee, "attendus.publiee"),
    resultatSimulation: new RegExp(ef019.attendus.resultatSimulation, "u") } };

exiger(ef007.joursPeriode > ef007.joursDepuisCasDeclare, "EF-007 : le cas déclaré tombe dans la période");
valeursAuGabarit(ef007.indicateur.gabaritCode);
valeursAuGabarit(ef007.patientDeclare.gabaritNam);

/** EF-007, EF-008 (ST-24) — taux ventilé par pathogène : organisme du résultat, cas déclaré sans résultat « non attribué ». */
export const EF007 = { ...ef007, tenant: texte(ef007.tenant, "tenant"), programme: programmeA51(ef007.programme, "EF-007"),
  axe: texte(ef007.axe, "axe"),
  attendus: Object.fromEntries(Object.entries(ef007.attendus).map(([cle, valeur]) => [cle, texte(valeur, `attendus.${cle}`)])) as
    typeof ef007.attendus };

exiger(Number.isInteger(ef006.joursDepuisPortage) && ef006.joursDepuisPortage >= 0, "EF-006 : début du portage jamais futur");

/** EF-006, A.4.3 (ST-28) — statut de porteur renvoyé au système d'admission, à la déclaration puis à la levée du portage. */
exiger(ef006.attendus.statuts.length > 0, "EF-006 : au moins un statut admis");

export const EF006 = { ...ef006, tenant: texte(ef006.tenant, "tenant"), attendus: { nature: texte(ef006.attendus.nature, "attendus.nature"),
  destination: texte(ef006.attendus.destination, "attendus.destination"),
  statut: new RegExp(`^(?:${ef006.attendus.statuts.map((statut) => texte(statut, "attendus.statuts[]")).join("|")})$`, "u") } };

valeursAuGabarit(a41.indicateurs.porteurs.gabaritCode);
valeursAuGabarit(a41.indicateurs.confirmes.gabaritCode);
valeursAuGabarit(a41.patient.gabaritNam);
exiger(a41.joursPeriode > a41.joursAvantAdmission && a41.joursAvantAdmission > a41.joursAvantCas && a41.joursAvantCas >= 0,
  "A.4.1 : admission puis cas, tous deux dans la période");
exiger(a41.patientsConfirmes >= 1 && a41.patientsConfirmes < a41.patientsDeclares, "A.4.9 : une partie seulement des cas est confirmée");

/** A.4.1, A.4.4, A.4.9 — patients porteurs d'un organisme résistant au numérateur d'un indicateur, puis restreints aux cas confirmés. */
export const A41 = { ...a41, tenant: texte(a41.tenant, "tenant"), programme: programmeA51(a41.programme, "A.4.1"),
  attendus: { taux: new RegExp(a41.attendus.taux, "u") } };

exiger(/^\d{4}-\d{2}-\d{2}$/.test(a52.premierEffet) && a52.premierEffet < new Date().toISOString().slice(0, 10),
  "A.5.2 : première date d'effet AAAA-MM-JJ passée");
exiger(Number(a52.heures.adaptee) > a51.heuresAvantPrelevement && a52.heures.enVigueur < a51.heuresAvantPrelevement,
  "A.5.2 : le prélèvement du jeu A.5.1 satisfait la version en vigueur, pas la version adaptée");
exiger(a52.valeurObservation.startsWith(`${a52.organisme.codeSource}^`), "A.5.2 : l'observation porte l'organisme dédié");
exiger(/^[a-z0-9-]+$/.test(a52.definition.prefixeCode), "A.5.2 : préfixe de code en minuscules, chiffres et -");

/** A.5.2, A.3.4 — version en vigueur révisée à l'écran et publiée par une autre personne ; organisme dédié, comme EF-019. */
const programmeA52: ProgrammeSpin = { ...programmeA51(a52.programme, "A.5.2"), organisme: a52.organisme,
  observation: { ...programmeA51(a52.programme, "A.5.2").observation, valeur: a52.valeurObservation } };

export const A52 = { ...a52, tenant: texte(a52.tenant, "tenant"), programme: programmeA52,
  publiee: (numero: number, effet: string) => a52.attendus.publiee.replace("{numero}", String(numero)).replace("{effet}", effet) };

valeursAuGabarit(a31.locataire.gabaritCode);
valeursAuGabarit(a31.role.gabaritCode);
exiger(a31.exemples.every((exemple) => a31.catalogues.programmes.valeurs.some((valeur) => valeur.code === exemple.programme)),
  "A.3.1 : chaque exemple vise un programme du catalogue");
exiger(a31.attendus.importer.includes(String(a31.exemples.length)), "A.5.3 : le bouton d'import annonce chaque exemple");

/** A.3.1, A.5.3 — catalogues à la nomenclature des programmes, jeu de définitions de référence importé en brouillons. */
export const A31 = { ...a31,
  /** Ligne d'un exemple : son code puis le code de son programme dans la nomenclature de l'organisation (une alternative par exemple). */
  ligneExemple: new RegExp(`^(?:${a31.exemples.map((exemple) => `${exemple.code} — .+${exemple.programme}`).join("|")})`, "su") };

/** Critère de l'annexe 7.00 (section A) et ses preuves de bout en bout. */
export interface ExigenceFonctionnelle {
  readonly id: string; readonly exigence: string; readonly obligatoire: boolean;
  readonly specifications: readonly string[]; readonly scenarios: readonly string[];
}

exiger(exigencesFonctionnelles.exigences.every((exigence) => /^A\.\d+\.\d+(\.\d+)?$/.test(exigence.id)), "matrice : identifiants A.x.y");
exiger(new Set(exigencesFonctionnelles.exigences.map((exigence) => exigence.id)).size === exigencesFonctionnelles.exigences.length,
  "matrice : identifiants distincts");
exiger(exigencesFonctionnelles.exigences.every((exigence) => exigence.specifications.length > 0), "matrice : au moins une spécification");

/** Matrice des exigences fonctionnelles (annexe 7.00, section A) → spécifications et fiches de scénarios. */
export const EXIGENCES_FONCTIONNELLES = { source: texte(exigencesFonctionnelles.source, "source"),
  exigences: exigencesFonctionnelles.exigences as readonly ExigenceFonctionnelle[] };

/** Exigence du catalogue de travail (EF-*, EFT-*) et ses preuves de bout en bout ; réserve s'il manque une réponse du client. */
export interface ExigenceCatalogue {
  readonly id: string; readonly exigence: string; readonly specifications: readonly string[]; readonly reserve?: string;
}

exiger(exigencesCatalogue.exigences.every((exigence) => /^EFT?-\d{3}$/.test(exigence.id)), "catalogue : identifiants EF-nnn ou EFT-nnn");
exiger(new Set(exigencesCatalogue.exigences.map((exigence) => exigence.id)).size === exigencesCatalogue.exigences.length,
  "catalogue : identifiants distincts");
exiger(exigencesCatalogue.exigences.every((exigence) => exigence.specifications.length > 0), "catalogue : au moins une spécification");

/** Matrice du catalogue de travail (02_exigences/01_exigences_fonctionnelles.md) → spécifications. */
export const EXIGENCES_CATALOGUE = { source: texte(exigencesCatalogue.source, "source"),
  exigences: exigencesCatalogue.exigences as readonly ExigenceCatalogue[] };

/**
 * Critère de l'annexe 7.00 (section B) : réponse proposée, spécifications qui le montrent à l'écran, pièces du dépôt qui le prouvent ;
 * pieceAProduire nomme la pièce annoncée par la réponse qui reste à joindre à l'offre.
 */
export interface ExigenceTechnique {
  readonly id: string; readonly exigence: string; readonly obligatoire: boolean; readonly reponse: string; readonly justification: string;
  readonly specifications: readonly string[]; readonly preuves: readonly string[]; readonly pieceAProduire?: string;
}

exiger(exigencesTechniques.exigences.every((exigence) => /^B\.\d+\.\d+$/.test(exigence.id)), "section B : identifiants B.x.y");
exiger(new Set(exigencesTechniques.exigences.map((exigence) => exigence.id)).size === exigencesTechniques.exigences.length,
  "section B : identifiants distincts");
exiger(exigencesTechniques.exigences.every((exigence) => exigence.specifications.length + exigence.preuves.length > 0),
  "section B : au moins une spécification ou une pièce");

/** Matrice des exigences techniques (annexe 7.00, section B) → spécifications et pièces. */
export const EXIGENCES_TECHNIQUES = { source: texte(exigencesTechniques.source, "source"),
  exigences: exigencesTechniques.exigences as readonly ExigenceTechnique[] };

exiger(st68.ecranSignale.startsWith("/") && !st68.ecranSignale.includes("?"), "st68 : écran signalé = chemin interne, sans chaîne de requête");
exiger(/#/.test(st68.billet.gabaritTitre) && st68.billet.gabaritTitre.length <= 120, "st68 : titre unique de 1 à 120 caractères");
exiger(st68.billet.description.length >= 1 && st68.billet.description.length <= 4000, "st68 : description de 1 à 4 000 caractères");
exiger(/#/.test(st68.reponse.gabaritTexte), "st68 : réponse unique au tir");
exiger(/^P[1-4] — /.test(st68.billet.priorite), "st68 : libellé d'une priorité P1 à P4");
exiger(/^P[1-4] — /.test(st68.reclassement.priorite) && st68.reclassement.priorite !== st68.billet.priorite,
  "st68 : reclassement vers une autre priorité P1 à P4");
exiger(Object.values(st68.libelles).every((libelle) => libelle.trim().length > 0), "st68 : libellés de l'interface renseignés");
exiger(st68.operateur.permissions.includes("plateforme.soutien.lire") && st68.operateur.permissions.includes("plateforme.soutien.traiter"),
  "st68 : l'opérateur lit et traite les billets");

/**
 * ST-68 — billetterie de soutien : signalement avec capture attestée, file et fiche de l'éditeur, réponse lue par le demandeur,
 * reclassement et fermeture concurrente (409).
 */
export const ST68 = { ...st68, tenant: texte(st68.tenant, "tenant"), ecranSignale: texte(st68.ecranSignale, "ecranSignale") };

exiger(st67.profils.length === 6 && new Set(st67.profils).size === 6, "st67 : six profils métier distincts");
exiger(st67.profils.includes(st67.lecture.profil) && st67.profils.includes(st67.sansPatient.profil), "st67 : profils essayés parmi les six");
exiger([st67.lecture.page, st67.sansPatient.page].every((page) => page.startsWith("/") && !page.startsWith("/connexion")),
  "st67 : pages protégées internes");

/** ST-67 — profils métier de démonstration : proposés à la connexion locale, chacun avec ses seuls droits. */
export const ST67 = st67;

exiger(st77.ecran.startsWith("/") && !st77.ecran.includes("?"), "st77 : écran = chemin interne, sans chaîne de requête");
exiger(/#/.test(st77.gabaritLibelle) && st77.gabaritLibelle.length <= 80, "st77 : libellé unique de 1 à 80 caractères");
exiger(/^[A-Za-z0-9.#_-]+@[A-Za-z0-9_-]+(\.[A-Za-z0-9_-]+)+$/.test(st77.gabaritIdentite), "st77 : identité Entra au motif du serveur");
exiger(!/^[A-Za-z0-9._-]+@[A-Za-z0-9_-]+(\.[A-Za-z0-9_-]+)+$/.test(st77.identiteHorsMotif), "st77 : identité hors motif réellement invalide");
exiger(st77.libelles.revoquer.includes("{libelle}"), "st77 : bouton de révocation nommé d'après le libellé");
exiger([...Object.values(st77.libelles), ...Object.values(st77.attendus)].every((texte) => texte.trim().length > 0),
  "st77 : libellés et attendus renseignés");
/** ST-77 — comptes ODBC en mode MOT_DE_PASSE et rattachement Entra ID (quand l'installation l'offre). */
export const ST77 = st77;

/** ST-78 — thème clair, sombre ou celui de l'appareil, choisi dans Mon espace ou par le bouton du bandeau. */
exiger(st78.ecran.startsWith("/") && st78.ecranQuelconque.startsWith("/") && st78.ecran !== st78.ecranQuelconque,
  "st78 : deux écrans internes distincts");
exiger(/^[a-z.]+$/.test(st78.cleStockage), "st78 : clé de stockage en minuscules pointées");
exiger(Object.values(st78.libelles).every((texte) => texte.trim().length > 0) && st78.attendus.enregistre.trim().length > 0,
  "st78 : libellés et message renseignés");
exiger(st78.attendus.luminanceMaxFondSombre < st78.attendus.luminanceMinFondClair, "st78 : seuils de luminance ordonnés");

export const ST78 = st78;
