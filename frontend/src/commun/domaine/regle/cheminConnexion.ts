const CONNEXION = "/connexion";

/** Page de connexion, avec la page à retrouver après connexion et le motif de la fermeture, s'il y en a un. */
export function cheminConnexion(retour: string, motif: string | null): string {
  const parametres = new URLSearchParams({ retour });
  if (motif !== null) parametres.set("motif", motif);
  return `${CONNEXION}?${parametres.toString()}`;
}

/**
 * Page où revenir après connexion : un chemin interne seulement (« / » suivi d'autre chose qu'une barre oblique ou une barre
 * inverse), jamais la connexion elle-même ; sinon l'accueil. Empêche une redirection ouverte vers un autre site.
 */
export function retourApresConnexion(retour: string | null): string {
  if (retour === null || !/^\/(?![/\\])/.test(retour) || retour.startsWith(CONNEXION)) return "/";
  return retour;
}
