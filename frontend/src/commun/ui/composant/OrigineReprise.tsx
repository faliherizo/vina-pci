import { useTranslation } from "react-i18next";
import type { OrigineReprise as Origine } from "../../domaine/modele/OrigineReprise";

/**
 * Origine d'un portage ou d'une précaution repris, repliée par défaut sous la donnée (`<details>` natif, opérable au clavier) ; rien
 * pour une donnée saisie dans la plateforme. Les notes gardent leurs sauts de ligne.
 */
export function OrigineReprise({ origine }: { readonly origine: Origine | null }) {
  const { t } = useTranslation();
  if (origine === null) return null;
  return (
    <details className="origine-reprise">
      <summary>{t("commun.origineReprise.titre")}</summary>
      <dl>
        {origine.notes !== null && (
          <>
            <dt>{t("commun.origineReprise.notes")}</dt>
            <dd className="origine-reprise-notes">{origine.notes}</dd>
          </>
        )}
        {origine.prelevementLe !== null && (
          <>
            <dt>{t("commun.origineReprise.prelevement")}</dt>
            <dd>{t("commun.origineReprise.prelevementValeur", { le: origine.prelevementLe, resultat: origine.resultat ?? "" })}</dd>
          </>
        )}
      </dl>
    </details>
  );
}

