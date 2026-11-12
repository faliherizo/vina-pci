import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";
import type { SurveillanceGateway } from "../surveillance/application/port/SurveillanceGateway";
import type {
  Critere, Definition, NouvelleDefinition, ParametresSurveillance, Simulation,
} from "../surveillance/domaine/modele/Surveillance";

export const PARAMETRES_SANS_DESIGNATION: ParametresSurveillance = { catalogueProgrammesId: null, catalogues: [], programmes: [],
  organismes: [], specimens: [] };

/** Doublure en mémoire : mêmes refus que l'API (400 par champ, auto-approbation simulée par l'auteur « moi »). */
export class SurveillanceMemoire implements SurveillanceGateway {
  definitions: Definition[] = [];
  simulation: Simulation = { resultatsEvalues: 0, candidats: 0, estTronquee: false };
  private compteur = 0;

  constructor(public parametres: ParametresSurveillance = PARAMETRES_SANS_DESIGNATION) {}

  listerDefinitions(): Promise<readonly Definition[]> {
    return Promise.resolve([...this.definitions]);
  }

  creerDefinition(nouvelle: NouvelleDefinition): Promise<string> {
    if (nouvelle.programmeId === "") {
      return Promise.reject(new ErreurApi(400, "commun.validation.invalide",
        [{ champ: "programmeId", code: "surveillance.definition.programme-inconnu" }]));
    }
    this.compteur += 1;
    const id = `d-${String(this.compteur)}`;
    this.definitions.push({ id, code: nouvelle.code, libelles: { "fr-CA": nouvelle.libelle }, programmeId: nouvelle.programmeId,
      versions: [] });
    return Promise.resolve(id);
  }

  rediger(definition: string, criteres: readonly Critere[]): Promise<number> {
    if (criteres.length === 0) {
      return Promise.reject(new ErreurApi(400, "commun.validation.invalide",
        [{ champ: "criteres", code: "surveillance.criteres.nombre-invalide" }]));
    }
    let numero = 0;
    this.modifier(definition, (cible) => {
      const publiees = cible.versions.filter((version) => version.effetDu !== null);
      numero = publiees.length + 1;
      return [...publiees, { numero, criteres, auteur: "moi", effetDu: null, approbateur: null }];
    });
    return Promise.resolve(numero);
  }

  publier(definition: string, effetDu: string): Promise<void> {
    this.modifier(definition, (cible) => cible.versions.map((version) => (version.effetDu === null
      ? { ...version, effetDu: effetDu === "" ? "2026-11-11" : effetDu, approbateur: "autre" } : version)));
    return Promise.resolve();
  }

  simuler(): Promise<Simulation> {
    return Promise.resolve(this.simulation);
  }

  lireParametres(): Promise<ParametresSurveillance> {
    return Promise.resolve(this.parametres);
  }

  designer(catalogueProgrammes: string | null): Promise<void> {
    this.parametres = { ...this.parametres, catalogueProgrammesId: catalogueProgrammes };
    return Promise.resolve();
  }

  private modifier(id: string, versions: (cible: Definition) => Definition["versions"]): void {
    this.definitions = this.definitions.map((existante) => (existante.id === id ? { ...existante, versions: versions(existante) }
      : existante));
  }
}
