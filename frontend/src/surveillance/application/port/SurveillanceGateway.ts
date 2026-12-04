import type {
  AcquisitionCas, ChoixDecision, Critere, Definition, DetailCas, InstallationCas, NouvelleDefinition, PageCas, ParametresSurveillance, SaisieCas,
  JeuReference, Simulation, Transition,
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
  /** Registre paginé, filtré par patient et par acquisition s'ils sont donnés. */
  listerCas(page: number, patient: string | null, acquisition?: AcquisitionCas | null): Promise<PageCas>;
  /** Seuil d'acquisition nosocomiale en heures ; `null` tant que le tenant ne l'a pas fixé (ST-17). */
  lireSeuilNosocomial(): Promise<number | null>;
  /** Saisie vide : le seuil est retiré et les nouveaux cas restent d'acquisition indéterminée. */
  definirSeuilNosocomial(heures: string): Promise<void>;
  lireCas(id: string): Promise<DetailCas>;
  declarerCas(patient: string, saisie: SaisieCas): Promise<string>;
  corrigerCas(id: string, version: number, saisie: SaisieCas): Promise<void>;
  deciderCas(id: string, version: number, choix: ChoixDecision): Promise<void>;
  /** Installations actives du tenant, proposées à la déclaration. */
  listerInstallations(): Promise<readonly InstallationCas[]>;
  /** Jeu de référence comparé au tenant (ST-31) ; `null` si l'installation n'en livre aucun. */
  lireJeuReference(): Promise<JeuReference | null>;
  /** Importe en brouillons de l'éditeur les définitions nouvelles et modifiées ; rend le nombre de brouillons. */
  importerJeuReference(): Promise<number>;
}
