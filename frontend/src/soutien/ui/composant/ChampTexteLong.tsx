import { useId } from "react";
import { useTranslation } from "react-i18next";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";

interface Proprietes {
  readonly libelle: string;
  readonly nom: string;
  readonly erreur: unknown;
  readonly aide?: string;
  readonly estDesactive?: boolean;
}

/** Zone de texte libellée ; l'erreur du champ est affichée dessous, reliée par `aria-describedby` (WCAG 3.3.1). */
export function ChampTexteLong({ libelle, nom, erreur, aide, estDesactive = false }: Proprietes) {
  const { t } = useTranslation();
  const id = useId();
  const code = erreur instanceof ErreurApi ? erreur.erreurDuChamp(nom) : undefined;
  const descriptions = [aide === undefined ? null : `${id}-aide`, code === undefined ? null : `${id}-erreur`].filter(Boolean);
  return (
    <div className="champ">
      <label htmlFor={id}>{libelle}</label>
      {aide !== undefined && <p id={`${id}-aide`}>{aide}</p>}
      <textarea id={id} name={nom} rows={5} disabled={estDesactive} aria-invalid={code !== undefined}
        aria-describedby={descriptions.length > 0 ? descriptions.join(" ") : undefined} />
      {code !== undefined && <p id={`${id}-erreur`} className="erreur-champ">{t(`commun.erreur.${code}`)}</p>}
    </div>
  );
}
