import { Pagination } from "./Pagination";
import type { ListePaginee } from "./useListePaginee";

interface Proprietes {
  readonly liste: ListePaginee<unknown>;
}

/**
 * Pagination d'un tableau complet reçu en une fois (dix lignes par page, ST-58), proposée seulement quand il dépasse une page :
 * un tableau court reste sans commande superflue. Le tableau garde son propre message d'absence de données.
 */
export function PaginationSiLongue({ liste }: Proprietes) {
  if (liste.totalPages <= 1) return null;
  return <Pagination page={liste.page} totalPages={liste.totalPages} onChanger={liste.changerPage} />;
}
