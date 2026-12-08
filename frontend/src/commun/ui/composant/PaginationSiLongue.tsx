import { Pagination } from "./Pagination";
import type { ListePaginee } from "./useListePaginee";

interface Proprietes {
  readonly liste: ListePaginee<unknown>;
  /** Nom de la liste, en général la légende du tableau. */
  readonly libelle: string;
}

/**
 * Pagination d'un tableau complet reçu en une fois (dix lignes par page, ST-58), proposée seulement quand il dépasse une page :
 * un tableau court reste sans commande superflue. Le tableau garde son propre message d'absence de données.
 */
export function PaginationSiLongue({ liste, libelle }: Proprietes) {
  if (liste.totalPages <= 1) return null;
  return <Pagination libelle={libelle} page={liste.page} totalPages={liste.totalPages} onChanger={liste.changerPage} />;
}
