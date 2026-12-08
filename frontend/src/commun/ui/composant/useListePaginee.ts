import { useState } from "react";
import { correspond, decouper } from "../../domaine/regle/pagination";

/** État d'une liste complète (référentiel borné) filtrée et paginée côté client : dix éléments par page. */
export interface ListePaginee<T> {
  readonly visibles: readonly T[];
  readonly page: number;
  readonly totalPages: number;
  readonly filtre: string;
  readonly changerPage: (page: number) => void;
  readonly filtrer: (filtre: string) => void;
}

/** Mêmes éléments, dans le même ordre : une relecture inchangée (partage structurel de TanStack Query) garde la page courante. */
function memesElements<T>(avant: readonly T[], apres: readonly T[]): boolean {
  return avant.length === apres.length && avant.every((element, rang) => element === apres[rang]);
}

/**
 * Le filtre porte sur le texte rendu par `texte` ; changer de filtre ramène à la première page, de même qu'une liste dont les éléments
 * changent (rapport recalculé, autre axe) : la page 3 d'un résultat n'a pas de sens pour le suivant. Une liste dérivée doit donc garder
 * ses éléments d'un rendu à l'autre (`useMemo`).
 */
export function useListePaginee<T>(elements: readonly T[], texte: (element: T) => string): ListePaginee<T> {
  const [page, setPage] = useState(1);
  const [filtre, setFiltre] = useState("");
  const [precedents, setPrecedents] = useState(elements);
  if (!memesElements(precedents, elements)) {
    // Réinitialisation pendant le rendu (motif React « ajuster l'état quand une prop change »), sans effet ni rendu intermédiaire.
    setPrecedents(elements);
    setPage(1);
  }
  const decoupe = decouper(elements.filter((element) => correspond(texte(element), filtre)), page);
  return { ...decoupe, filtre, changerPage: setPage, filtrer: (nouveau) => { setFiltre(nouveau); setPage(1); } };
}

/** Texte de filtre d'un tableau paginé sans champ de filtre : toutes ses lignes sont retenues. */
export const SANS_FILTRE = (): string => "";
