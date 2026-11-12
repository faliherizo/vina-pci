import { useSessionUtilisateur } from "../../application/cas-utilisation/useConfiguration";

/**
 * Permissions effectives de l'utilisateur pour composer les menus (MT-06 a, règle 2). Pendant le chargement ou en cas d'échec :
 * `null`, et seul le tableau de bord reste proposé (le serveur refuse de toute façon ce qui n'est pas permis).
 */
export function usePermissions(): ReadonlySet<string> | null {
  const session = useSessionUtilisateur();
  return session.data === undefined ? null : new Set(session.data.permissions);
}
