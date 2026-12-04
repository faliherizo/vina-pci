import { useTranslation } from "react-i18next";
import { Link } from "react-router";
import type { Avis } from "../../domaine/modele/Avis";

interface Proprietes {
  readonly avis: readonly Avis[];
  readonly onLire: (avis: string) => void;
  readonly estOccupe: boolean;
}

/** Avis du plus récent au plus ancien (ST-32) : type, moment, lien vers la vue, « Marquer comme lu » tant qu'il ne l'est pas. */
export function ListeAvis({ avis, onLire, estOccupe }: Proprietes) {
  const { t, i18n } = useTranslation();
  const moment = new Intl.DateTimeFormat(i18n.language, { dateStyle: "short", timeStyle: "short" });
  return (
    <ul className="liste-avis">
      {avis.map((un) => {
        const libelle = t(`avis.type.${un.type}`, { defaultValue: un.type });
        return (
          <li key={un.id} className={un.lu ? "avis-lu" : "avis-non-lu"}>
            <p>
              <strong>{libelle}</strong> — {moment.format(new Date(un.emisLe))}
              {" "}<span>{t(un.lu ? "avis.etat.lu" : "avis.etat.nonLu")}</span>
            </p>
            <p className="actions">
              <Link to={un.chemin}>{t("avis.consulter", { type: libelle })}</Link>
              {!un.lu && (
                <button type="button" disabled={estOccupe} onClick={() => onLire(un.id)}>
                  {t("avis.marquerLu", { type: libelle })}
                </button>
              )}
            </p>
          </li>
        );
      })}
    </ul>
  );
}
