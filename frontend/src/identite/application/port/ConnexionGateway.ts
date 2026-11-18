import type { ProfilConnexion } from "../../domaine/modele/Connexion";

/**
 * Connexion (MT-02 ter) : profils proposés et ouverture d'une session pour l'un d'eux, rendue sous forme de jeton. Servie par
 * l'émetteur de démonstration en profil local (ADR 0018) ; ailleurs, les profils sont refusés et la connexion passe par le
 * fournisseur d'identité de l'organisation (MT-02).
 */
export interface ConnexionGateway {
  profils(): Promise<readonly ProfilConnexion[]>;
  ouvrir(profil: string): Promise<string>;
}
