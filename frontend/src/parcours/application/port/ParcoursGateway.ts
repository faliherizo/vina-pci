import type { CriteresReadmissions, CriteresSejours, InstallationParcours, PageRendezVousAttendus, PageSejours, Readmissions, Sejour } from "../../domaine/modele/Parcours";

/** Séjours d'un patient dans la portée de l'utilisateur (ST-04), installations et unités désignées par leur libellé. */
export interface ParcoursGateway {
  listerSejours(patient: string): Promise<readonly Sejour[]>;
  /** ST-16 a : séjours d'une installation, filtrés, triés et paginés par le serveur. */
  listerSejoursInstallation(criteres: CriteresSejours): Promise<PageSejours>;
  /** ST-18 : taux de réadmission d'une installation et détail paginé par le serveur. */
  calculerReadmissions(criteres: CriteresReadmissions): Promise<Readmissions>;
  /** Installations actives du tenant, proposées au filtre. */
  listerInstallations(): Promise<readonly InstallationParcours[]>;
  /** ST-51 : porteurs attendus en clinique, paginés par le serveur. */
  listerRendezVousAttendus(page: number): Promise<PageRendezVousAttendus>;
}
