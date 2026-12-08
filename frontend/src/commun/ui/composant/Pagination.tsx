import { useLayoutEffect, useRef } from "react";
import { useTranslation } from "react-i18next";

interface Proprietes {
  /** Nom de la liste paginée (légende du tableau, titre de la section) : deux navigations d'un même écran ne se confondent pas. */
  readonly libelle: string;
  readonly page: number;
  readonly totalPages: number;
  readonly onChanger: (page: number) => void;
}

/**
 * Navigation entre pages d'un tableau (normes §5) : boutons natifs, position annoncée. Le bouton qui atteint la première ou la
 * dernière page devient inactif : le focus passe alors au bouton opposé plutôt que de retomber sur le document (WCAG 2.4.3).
 * Le déplacement suit le rendu de la nouvelle page, et non le clic : avec deux pages, le bouton opposé est encore inactif au moment
 * du clic, et une page lue sur le serveur n'arrive qu'avec la réponse.
 */
export function Pagination({ libelle, page, totalPages, onChanger }: Proprietes) {
  const { t } = useTranslation();
  const precedente = useRef<HTMLButtonElement>(null);
  const suivante = useRef<HTMLButtonElement>(null);
  const clique = useRef<HTMLButtonElement | null>(null);
  useLayoutEffect(() => {
    const bouton = clique.current;
    clique.current = null;
    if (!bouton?.disabled) return;
    const garde = document.activeElement === bouton || document.activeElement === document.body;
    if (garde) (bouton === suivante.current ? precedente.current : suivante.current)?.focus();
  }, [page, totalPages]);
  const aller = (cible: number, bouton: HTMLButtonElement | null) => {
    clique.current = bouton;
    onChanger(cible);
  };
  return (
    <nav aria-label={t("commun.pagination.libelle", { liste: libelle })} className="pagination">
      <button ref={precedente} type="button" disabled={page <= 1} onClick={() => { aller(page - 1, precedente.current); }}>
        {t("commun.pagination.precedente")}
      </button>
      <span aria-live="polite">{t("commun.pagination.position", { page, total: Math.max(totalPages, 1) })}</span>
      <button ref={suivante} type="button" disabled={page >= totalPages} onClick={() => { aller(page + 1, suivante.current); }}>
        {t("commun.pagination.suivante")}
      </button>
    </nav>
  );
}
