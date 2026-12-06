import type { DetailEclosion, ParametresEclosion } from "../eclosion/domaine/modele/Eclosion";
import { EclosionMemoire } from "./EclosionMemoire";

/** Données de test du module eclosion (ST-06) : paramètres désignés, fiches et doublure peuplée. */
export const valeur = (id: string, code: string, estEnVigueur = true) => ({ id, code, libelles: { "fr-CA": code }, estEnVigueur });

export const PARAMETRES: ParametresEclosion = { catalogueCategoriesId: "k-c", catalogueAgentsId: "k-a", catalogueMesuresId: "k-m",
  catalogueProgrammesId: "k-p", catalogues: [{ id: "k-c", code: "CATEGORIES", libelles: { "fr-CA": "Catégories" } }],
  categories: [valeur("c-cd", "COURTE-DUREE")], agents: [valeur("a-noro", "NOROVIRUS")], mesures: [valeur("m-iso", "ISOLEMENT"),
    valeur("m-ret", "RETIREE", false)], programmes: [valeur("g-gastro", "GASTRO")], regles: [{ programmeId: "g-gastro", seuil: 3, fenetreJours: 2 }] };

export function fiche(id: string, numero: string, fin: string | null = null): DetailEclosion {
  return { eclosion: { id, numero, categorieId: "c-cd", agentId: null, debut: "2026-03-01", fin, lieux: ["i-hull"], nombreCas: 0 },
    ouvertePar: "moi", ouverteLe: "2026-03-01T10:00:00Z", mesures: [], cas: [], cloture: null, courbe: [],
    reprisDe: null };
}

export function memoire(...fiches: DetailEclosion[]): EclosionMemoire {
  const eclosion = new EclosionMemoire(PARAMETRES);
  eclosion.fiches = fiches;
  eclosion.installations = [{ id: "i-hull", code: "HULL", nom: "Hôpital de Hull" }, { id: "i-gat", code: "GAT", nom: "Gatineau" }];
  return eclosion;
}
