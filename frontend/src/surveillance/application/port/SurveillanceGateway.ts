import type {
  ChoixDecision, Critere, Definition, DetailCas, InstallationCas, NouvelleDefinition, PageCas, ParametresSurveillance, SaisieCas,
  Simulation, Transition,
} from "../../domaine/modele/Surveillance";

/** Définitions versionnées et paramètres du tenant (ST-03, UI-37) ; cas, décisions et workflow (ST-02, UI-38). */
export interface SurveillanceGateway {
  listerDefinitions(): Promise<readonly Definition[]>;
  creerDefinition(nouvelle: NouvelleDefinition): Promise<string>;
  rediger(definition: string, criteres: readonly Critere[]): Promise<number>;
  publier(definition: string, effetDu: string): Promise<void>;
  simuler(definition: string, numero: number, jours: number): Promise<Simulation>;
  lireParametres(): Promise<ParametresSurveillance>;
  designer(catalogueProgrammes: string | null): Promise<void>;
  designerCataloguesWorkflow(etats: string | null, motifs: string | null): Promise<void>;
  definirRegles(etatInitial: string, transitions: readonly Transition[]): Promise<void>;
  /** Registre paginé, filtré par patient s'il est donné. */
  listerCas(page: number, patient: string | null): Promise<PageCas>;
  lireCas(id: string): Promise<DetailCas>;
  declarerCas(patient: string, saisie: SaisieCas): Promise<string>;
  corrigerCas(id: string, version: number, saisie: SaisieCas): Promise<void>;
  deciderCas(id: string, version: number, choix: ChoixDecision): Promise<void>;
  /** Installations actives du tenant, proposées à la déclaration. */
  listerInstallations(): Promise<readonly InstallationCas[]>;
}
