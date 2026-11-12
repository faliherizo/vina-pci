import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import type { Cas, ValeurCatalogue, WorkflowCas } from "../modele/Surveillance";

/** État courant d'un cas : celui de sa dernière décision, sinon l'état initial du workflow (null : non configuré). */
export function etatCourant(cas: Cas, workflow: WorkflowCas): string | null {
  return cas.etatId ?? workflow.etatInitialId;
}

/** États d'arrivée que le workflow permet depuis l'état courant du cas (règle 2). */
export function arriveesPossibles(cas: Cas, workflow: WorkflowCas): readonly string[] {
  const depart = etatCourant(cas, workflow);
  return workflow.transitions.filter((transition) => transition.departId === depart).map((transition) => transition.arriveeId);
}

/** Seul un cas déclaré et sans décision se corrige (règle 8). */
export function estModifiable(cas: Cas): boolean {
  return cas.origine.nature === "declaration" && cas.etatId === null;
}

/** « Code — libellé » d'une valeur de catalogue dans la langue demandée ; à défaut, son identifiant (autre catalogue). */
export function libelleValeur(valeurs: readonly ValeurCatalogue[], id: string | null, langue: string): string {
  const valeur = valeurs.find((candidate) => candidate.id === id);
  return valeur === undefined ? (id ?? "") : `${valeur.code} — ${libelleTraduit(valeur.libelles, langue, valeur.code)}`;
}
