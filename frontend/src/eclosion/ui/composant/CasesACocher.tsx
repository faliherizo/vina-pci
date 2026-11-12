import { useId } from "react";
import { useTranslation } from "react-i18next";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import type { OptionSelection } from "../../../commun/ui/composant/ChampSelection";

interface Proprietes {
  readonly legende: string;
  readonly nom: string;
  readonly options: readonly OptionSelection[];
  readonly cochees: readonly string[];
  readonly erreur: unknown;
  readonly vide: string;
}

/** Groupe de cases libellé (cibles de 44 px) ; l'erreur de l'API pour ce champ est affichée et reliée au groupe (WCAG 3.3.1). */
export function CasesACocher({ legende, nom, options, cochees, erreur, vide }: Proprietes) {
  const { t } = useTranslation();
  const id = useId();
  const code = erreur instanceof ErreurApi ? erreur.erreurDuChamp(nom) : undefined;
  return (
    <fieldset aria-describedby={code === undefined ? undefined : `${id}-erreur`} aria-invalid={code !== undefined}>
      <legend>{legende}</legend>
      {options.length === 0 && <p>{vide}</p>}
      {options.map((option) => (
        <label key={option.valeur} className="case">
          <input type="checkbox" name={nom} value={option.valeur} defaultChecked={cochees.includes(option.valeur)} />
          {` ${option.libelle}`}
        </label>
      ))}
      {code !== undefined && <p id={`${id}-erreur`} className="erreur-champ">{t(`commun.erreur.${code}`)}</p>}
    </fieldset>
  );
}
