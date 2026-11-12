import { useId } from "react";
import { useTranslation } from "react-i18next";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import type { CategorieRetention } from "../../domaine/modele/Retention";

interface Proprietes {
  readonly categorie: CategorieRetention;
  readonly jours: number | undefined;
  readonly erreur: unknown;
}

/** Durée d'une catégorie, en jours, avec ses bornes ; vide = conservée sans limite. Erreur reliée au champ (WCAG 3.3.1). */
export function ChampDuree({ categorie, jours, erreur }: Proprietes) {
  const { t } = useTranslation();
  const id = useId();
  const code = erreur instanceof ErreurApi ? erreur.erreurDuChamp(`durees.${categorie.nom}`) : undefined;
  const descriptions = [`${id}-aide`, code === undefined ? null : `${id}-erreur`].filter(Boolean).join(" ");
  return (
    <div className="champ">
      <label htmlFor={id}>{t(`retention.categorie.${categorie.nom}`)}</label>
      <p id={`${id}-aide`}>{t("retention.aide", { minimum: categorie.minimum, maximum: categorie.maximum })}</p>
      <input id={id} name={categorie.nom} type="text" inputMode="numeric" defaultValue={jours === undefined ? "" : String(jours)}
        aria-invalid={code !== undefined} aria-describedby={descriptions} />
      {code !== undefined && <p id={`${id}-erreur`} className="erreur-champ">{t(`commun.erreur.${code}`)}</p>}
    </div>
  );
}
