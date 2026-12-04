import type {
  ComplementDeces, CriteresRapportMortalite, Deces, InstallationMortalite, NouveauDeces, RapportMortalite, ValeurLibellee,
} from "../../domaine/modele/Mortalite";

/** Décès d'un patient et rapport de mortalité (ST-22, A.4.6, A.4.8, UI-71). */
export interface MortaliteGateway {
  /** Décès actif du patient, `null` s'il n'en a pas. */
  lireDeces(patient: string): Promise<Deces | null>;
  declarer(patient: string, nouveau: NouveauDeces): Promise<string>;
  retirer(patient: string, deces: string): Promise<void>;
  /** Cause et imputabilité d'un décès actif, reçu ou saisi (ST-34) ; la date ne change pas. */
  completer(patient: string, deces: string, complement: ComplementDeces): Promise<void>;
  rapporter(criteres: CriteresRapportMortalite): Promise<RapportMortalite>;
  /** Installations actives du tenant, pour la saisie, le filtre et le libellé des lignes. */
  listerInstallations(): Promise<readonly InstallationMortalite[]>;
  /** Agents du catalogue désigné pour les portages, pour libeller le statut de porteur. */
  listerAgents(): Promise<readonly ValeurLibellee[]>;
  /** Programmes du catalogue désigné pour la surveillance, pour libeller le diagnostic. */
  listerProgrammes(): Promise<readonly ValeurLibellee[]>;
}
