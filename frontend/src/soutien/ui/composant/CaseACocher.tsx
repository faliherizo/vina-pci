import { useId } from "react";
import { useTranslation } from "react-i18next";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";

interface Proprietes {
  readonly libelle: string;
  readonly nom: string;
  readonly erreur: unknown;
  /** Case contrôlée par le parent (ex. capture jointe) ; absente : case libre, lue à la soumission. */
  readonly estCochee?: boolean;
  readonly onBasculer?: (estCochee: boolean) => void;
}

/** Case libellée de 44 px ; l'erreur du champ (consentement requis) est reliée par `aria-describedby`. */
export function CaseACocher({ libelle, nom, erreur, estCochee, onBasculer }: Proprietes) {
  const { t } = useTranslation();
  const id = useId();
  const code = erreur instanceof ErreurApi ? erreur.erreurDuChamp(nom) : undefined;
  return (
    <div>
      <div className="case">
        <input id={id} type="checkbox" name={nom} checked={estCochee} onChange={(evenement) => onBasculer?.(evenement.target.checked)}
          aria-invalid={code !== undefined} aria-describedby={code === undefined ? undefined : `${id}-erreur`} />
        <label htmlFor={id}>{libelle}</label>
      </div>
      {code !== undefined && <p id={`${id}-erreur`} className="erreur-champ">{t(`commun.erreur.${code}`)}</p>}
    </div>
  );
}
