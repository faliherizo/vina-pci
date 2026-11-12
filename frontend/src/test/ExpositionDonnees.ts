import type { ParametresExposition } from "../exposition/domaine/modele/Exposition";
import { ExpositionMemoire } from "./ExpositionMemoire";

/** Données de test du module exposition (ST-03 bis) : types désignés, modes, installations. */
export const valeur = (id: string, code: string, estEnVigueur = true) => ({ id, code, libelles: { "fr-CA": code }, estEnVigueur });

export const PARAMETRES: ParametresExposition = { catalogueTypesId: "k-t",
  catalogues: [{ id: "k-t", code: "TYPES", libelles: { "fr-CA": "Types d'exposition" } }],
  types: [valeur("x-vent", "VENTILATEUR"), valeur("x-int", "INTERVENTION"), valeur("x-ret", "RETIRE", false)],
  denombrements: [{ typeId: "x-vent", mode: "JOURS" }] };

export function memoire(): ExpositionMemoire {
  const exposition = new ExpositionMemoire(PARAMETRES);
  exposition.installations = [{ id: "i-hull", code: "HULL", nom: "Hôpital de Hull" }];
  return exposition;
}
