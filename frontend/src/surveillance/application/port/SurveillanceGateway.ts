import type { Critere, Definition, NouvelleDefinition, ParametresSurveillance, Simulation } from "../../domaine/modele/Surveillance";

/** Définitions de surveillance versionnées et paramètres du tenant (ST-03, UI-37). */
export interface SurveillanceGateway {
  listerDefinitions(): Promise<readonly Definition[]>;
  creerDefinition(nouvelle: NouvelleDefinition): Promise<string>;
  rediger(definition: string, criteres: readonly Critere[]): Promise<number>;
  publier(definition: string, effetDu: string): Promise<void>;
  simuler(definition: string, numero: number, jours: number): Promise<Simulation>;
  lireParametres(): Promise<ParametresSurveillance>;
  designer(catalogueProgrammes: string | null): Promise<void>;
}
