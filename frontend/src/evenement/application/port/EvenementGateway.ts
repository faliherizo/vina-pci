import type { CriteresRapport, Evenement, FormulaireAlerte, FormulaireSaisie, InstallationEvenement, NouvelEvenement, Page, RapportEvenements } from "../../domaine/modele/Evenement";

/** Événements de la fiche patient et formulaires publiés (MT-06 b). */
export interface EvenementGateway {
  listerFormulaires(): Promise<readonly FormulaireSaisie[]>;
  listerEvenements(patient: string, page: number): Promise<Page<Evenement>>;
  saisir(patient: string, nouvel: NouvelEvenement): Promise<string>;
  listerInstallations(): Promise<readonly InstallationEvenement[]>;
  /** ST-19 : répartition des événements d'un formulaire par la valeur d'un champ de liste, et détail paginé. */
  rapporter(criteres: CriteresRapport): Promise<RapportEvenements>;
  /** ST-23 : formulaires publiés et leur désignation ; la nouvelle désignation remplace la précédente. */
  lireAlertes(): Promise<readonly FormulaireAlerte[]>;
  designerAlertes(formulaires: readonly string[]): Promise<void>;
}
