import ecrans from "../donnees/ecrans.json" with { type: "json" };
import mt03 from "../donnees/mt03-installations.json" with { type: "json" };
import mt04 from "../donnees/mt04-catalogues.json" with { type: "json" };
import st13 from "../donnees/st13-patients.json" with { type: "json" };

/** Données de test lues depuis JSON et validées au chargement : aucun littéral métier dans les tests (normes §6.2). */
export interface Ecran { readonly nom: string; readonly chemin: string; readonly titre: string }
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

export const ECRANS: readonly Ecran[] = ecrans.ecrans.map((ecran) => ({
  nom: texte(ecran.nom, "ecrans[].nom"), chemin: texte(ecran.chemin, "ecrans[].chemin"), titre: texte(ecran.titre, "ecrans[].titre"),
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
  attendus: {
    enVigueur: texte(mt04.attendus.enVigueur, "attendus.enVigueur"),
    horsVigueur: texte(mt04.attendus.horsVigueur, "attendus.horsVigueur"),
    valeurDejaUtilisee: texte(mt04.attendus.valeurDejaUtilisee, "attendus.valeurDejaUtilisee"),
    cibleRequise: texte(mt04.attendus.cibleRequise, "attendus.cibleRequise"),
  },
};
