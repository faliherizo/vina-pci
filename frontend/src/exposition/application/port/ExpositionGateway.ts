import type {
  DemandeDenominateurs, Denombrement, Denominateurs, Exposition, InstallationExposition, NouvelleExposition, Page, ParametresExposition,
} from "../../domaine/modele/Exposition";

/** Expositions d'un patient, dénominateurs et paramètres du tenant (ST-03 bis, UI-41). */
export interface ExpositionGateway {
  listerExpositions(patient: string, page: number): Promise<Page<Exposition>>;
  declarer(patient: string, nouvelle: NouvelleExposition): Promise<string>;
  retirer(patient: string, exposition: string, fin: string): Promise<void>;
  calculerDenominateurs(demande: DemandeDenominateurs): Promise<Denominateurs>;
  lireParametres(): Promise<ParametresExposition>;
  designer(catalogueTypesId: string | null): Promise<void>;
  /** ST-37 : désigne (ou retire, `null`) le catalogue des chirurgiens dans le référentiel du tenant. */
  designerChirurgiens(catalogueChirurgiensId: string | null): Promise<void>;
  definirDenombrements(denombrements: readonly Denombrement[]): Promise<void>;
  listerInstallations(): Promise<readonly InstallationExposition[]>;
}
