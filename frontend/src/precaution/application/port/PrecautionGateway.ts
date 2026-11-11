import type {
  DesignationPrecaution, InstallationGeree, LeveePrecaution, NouvellePrecaution, PagePrecautions, ParametresPrecaution,
} from "../../domaine/modele/Precaution";

/** Précautions d'un patient et paramètres du tenant (ST-04, UI-36). */
export interface PrecautionGateway {
  lister(patient: string, page: number): Promise<PagePrecautions>;
  declarer(patient: string, nouvelle: NouvellePrecaution): Promise<string>;
  lever(patient: string, precaution: string, levee: LeveePrecaution): Promise<void>;
  lireParametres(): Promise<ParametresPrecaution>;
  designer(designation: DesignationPrecaution): Promise<void>;
  /** Installations du tenant visibles par l'utilisateur, proposées à la déclaration. */
  listerInstallations(): Promise<readonly InstallationGeree[]>;
}
