import type { Indicateur, ParametresAnalytique } from "../analytique/domaine/modele/Analytique";
import { AnalytiqueMemoire } from "./AnalytiqueMemoire";

/** Données de test du module analytique (ST-08) : programme, états et type d'exposition désignés, installation de Hull. */
const valeur = (id: string, code: string, estEnVigueur = true) => ({ id, code, libelles: { "fr-CA": code }, estEnVigueur });

export const PARAMETRES: ParametresAnalytique = {
  programmes: [valeur("p-sarm", "SARM"), valeur("p-ancien", "ANCIEN", false)],
  etats: [valeur("e-confirme", "CONFIRME"), valeur("e-valider", "A-VALIDER")],
  typesExposition: [valeur("t-vent", "VENTILATEUR")],
};

export const SARM: Indicateur = { id: "ind-sarm", code: "sarm-1000", libelles: { "fr-CA": "SARM nosocomial" }, version: 1,
  formule: { programmeId: "p-sarm", etats: ["e-confirme"], denominateur: "PATIENTS_JOURS", typeExpositionId: null, multiplicateur: 1000 } };

export function memoire(): AnalytiqueMemoire {
  const analytique = new AnalytiqueMemoire(PARAMETRES);
  analytique.installations = [{ id: "i-hull", code: "HULL", nom: "Hôpital de Hull" }];
  analytique.indicateurs = [SARM];
  return analytique;
}
