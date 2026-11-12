import type { Evenement, FormulaireSaisie, InstallationEvenement, NouvelEvenement, Page } from "../../domaine/modele/Evenement";

/** Événements de la fiche patient et formulaires publiés (MT-06 b). */
export interface EvenementGateway {
  listerFormulaires(): Promise<readonly FormulaireSaisie[]>;
  listerEvenements(patient: string, page: number): Promise<Page<Evenement>>;
  saisir(patient: string, nouvel: NouvelEvenement): Promise<string>;
  listerInstallations(): Promise<readonly InstallationEvenement[]>;
}
