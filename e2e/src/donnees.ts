import ecrans from "../donnees/ecrans.json" with { type: "json" };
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
