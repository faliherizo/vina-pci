import { useId } from "react";
import { useTranslation } from "react-i18next";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";

interface Proprietes {
  readonly libelle: string;
  readonly nom: string;
  readonly erreur: unknown;
}

/** Date et heure locales (`datetime-local`) ; l'erreur de l'API pour ce champ y est reliée (WCAG 3.3.1). */
export function ChampMoment({ libelle, nom, erreur }: Proprietes) {
  const { t } = useTranslation();
  const id = useId();
  const code = erreur instanceof ErreurApi ? erreur.erreurDuChamp(nom) : undefined;
  return (
    <div className="champ">
      <label htmlFor={id}>{libelle}</label>
      <input id={id} name={nom} type="datetime-local" aria-invalid={code !== undefined}
        aria-describedby={code === undefined ? undefined : `${id}-erreur`} />
      {code !== undefined && <p id={`${id}-erreur`} className="erreur-champ">{t(`commun.erreur.${code}`)}</p>}
    </div>
  );
}
