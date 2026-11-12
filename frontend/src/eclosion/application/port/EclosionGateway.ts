import type {
  CasCandidat, DesignationEclosion, DetailEclosion, Eclosion, InstallationEclosion, NouvelleEclosion, Page, ParametresEclosion,
  Perimetre, Rattachement, RegleSignal, Signal,
} from "../../domaine/modele/Eclosion";

/** Registre, fiche, suivi et paramètres des éclosions (ST-06, UI-40). */
export interface EclosionGateway {
  /** Registre paginé ; `ouvertes` : les éclosions ouvertes seulement. */
  listerEclosions(page: number, ouvertes: boolean): Promise<Page<Eclosion>>;
  lireEclosion(id: string): Promise<DetailEclosion>;
  ouvrir(nouvelle: NouvelleEclosion): Promise<string>;
  ajuster(id: string, perimetre: Perimetre): Promise<void>;
  rattacher(id: string, rattachement: Rattachement): Promise<void>;
  cloturer(id: string, fin: string): Promise<void>;
  listerSignaux(): Promise<readonly Signal[]>;
  lireParametres(): Promise<ParametresEclosion>;
  designer(designation: DesignationEclosion): Promise<void>;
  definirRegles(regles: readonly RegleSignal[]): Promise<void>;
  /** Installations actives du tenant : lieux d'une éclosion. */
  listerInstallations(): Promise<readonly InstallationEclosion[]>;
  /** Cas de surveillance, paginés, proposés au rattachement. */
  listerCas(page: number): Promise<Page<CasCandidat>>;
}
