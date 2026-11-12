import type { CatalogueTenant, ChampSaisi, Formulaire, NouveauFormulaire } from "../../domaine/modele/Formulaire";
import type { Session, TableauDeBord } from "../../domaine/modele/Session";

/** Session de l'utilisateur et tableau de bord du tenant (MT-06 a) ; formulaires d'événement (MT-06 b). */
export interface ConfigurationGateway {
  lireSession(): Promise<Session>;
  lireTableauDeBord(): Promise<TableauDeBord>;
  definirTableauDeBord(indicateurs: readonly string[]): Promise<void>;
  listerFormulaires(): Promise<readonly Formulaire[]>;
  creerFormulaire(nouveau: NouveauFormulaire): Promise<string>;
  redigerFormulaire(formulaire: string, champs: readonly ChampSaisi[]): Promise<void>;
  publierFormulaire(formulaire: string): Promise<void>;
  listerCatalogues(): Promise<readonly CatalogueTenant[]>;
}
