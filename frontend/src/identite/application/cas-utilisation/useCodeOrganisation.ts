import { useFournisseurIdentite } from "./useFournisseurIdentite";

/** Organisation proposée à la connexion : celle du lien direct, sinon celle du sous-domaine où le client est servi (ST-64). */
export function useCodeOrganisation(lienDirect: string | null): string | null {
  const fournisseur = useFournisseurIdentite();
  return lienDirect ?? fournisseur.organisationDeLAdresse();
}
