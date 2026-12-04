import { useId } from "react";
import { useTranslation } from "react-i18next";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";

/** Longueur maximale de la cause (ST-22, H-4), la même que celle que l'API impose. */
export const LONGUEUR_MAXIMALE_CAUSE = 250;

interface Proprietes {
  readonly erreur: unknown;
  /** Cause déjà connue (complément, ST-34) ; vide à la déclaration. */
  readonly valeurInitiale?: string;
}

/** Cause du décès : texte borné ; l'erreur de l'API sur `cause` est affichée et reliée au champ (WCAG 3.3.1). */
export function ChampCause({ erreur, valeurInitiale = "" }: Proprietes) {
  const { t } = useTranslation();
  const id = useId();
  const code = erreur instanceof ErreurApi ? erreur.erreurDuChamp("cause") : undefined;
  const descriptions = [`${id}-aide`, code === undefined ? null : `${id}-erreur`].filter(Boolean).join(" ");
  return (
    <div className="champ">
      <label htmlFor={id}>{t("mortalite.champ.cause")}</label>
      <p id={`${id}-aide`}>{t("mortalite.aideCause", { longueur: LONGUEUR_MAXIMALE_CAUSE })}</p>
      <textarea id={id} name="cause" rows={3} maxLength={LONGUEUR_MAXIMALE_CAUSE} defaultValue={valeurInitiale}
        aria-invalid={code !== undefined} aria-describedby={descriptions} />
      {code !== undefined && <p id={`${id}-erreur`} className="erreur-champ">{t(`commun.erreur.${code}`)}</p>}
    </div>
  );
}
