import { PRIORITES, type Priorite, type StatutBillet } from "../modele/Billet";

/** Délai de l'annexe 5 : heures pour la prise en charge d'un P1, jours ouvrables sinon. */
export interface Delai {
  readonly valeur: number;
  readonly unite: "heures" | "joursOuvrables";
}

export interface NiveauDeService {
  readonly priseEnCharge: Delai;
  readonly resolution: Delai;
}

const jours = (valeur: number): Delai => ({ valeur, unite: "joursOuvrables" });

/** Annexe 5 du devis, reprise telle quelle (ST-68, CA-2) ; le serveur calcule les échéances, le client les explique. */
const NIVEAUX: Readonly<Record<Priorite, NiveauDeService>> = {
  P1: { priseEnCharge: { valeur: 4, unite: "heures" }, resolution: jours(1) },
  P2: { priseEnCharge: jours(1), resolution: jours(2) },
  P3: { priseEnCharge: jours(2), resolution: jours(4) },
  P4: { priseEnCharge: jours(5), resolution: jours(10) },
};

export function niveauDeService(priorite: Priorite): NiveauDeService {
  return NIVEAUX[priorite];
}

/** Un billet fermé ne reçoit plus de réponse (`soutien.billet-ferme`). */
export function estOuvertAuxReponses(statut: StatutBillet): boolean {
  return statut !== "FERME";
}

/** Statuts que l'opérateur peut encore choisir : « résolu » tant qu'il ne l'est pas, « fermé » tant qu'il n'est pas fermé. */
export function statutsFinauxPossibles(statut: StatutBillet): readonly ("RESOLU" | "FERME")[] {
  if (statut === "FERME") return [];
  return statut === "RESOLU" ? ["FERME"] : ["RESOLU", "FERME"];
}

/** Priorité choisie dans un formulaire ; toute autre valeur (aucun choix compris) : `null`. */
export function prioriteSaisie(valeur: string): Priorite | null {
  return PRIORITES.find((priorite) => priorite === valeur) ?? null;
}
