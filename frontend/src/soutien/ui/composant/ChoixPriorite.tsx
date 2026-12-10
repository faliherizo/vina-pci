import { useId } from "react";
import { useTranslation } from "react-i18next";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { PRIORITES, type Priorite } from "../../domaine/modele/Billet";
import { niveauDeService, type Delai } from "../../domaine/regle/priorites";

interface Proprietes {
  readonly nom: string;
  readonly erreur: unknown;
  readonly valeurInitiale?: Priorite;
}

/** Priorité en boutons radio ; chacun est décrit par la catégorisation et les délais de l'annexe 5 (ST-68, CA-7). */
export function ChoixPriorite({ nom, erreur, valeurInitiale }: Proprietes) {
  const { t } = useTranslation();
  const id = useId();
  const code = erreur instanceof ErreurApi ? erreur.erreurDuChamp(nom) : undefined;
  const delai = (valeur: Delai) => t(`soutien.delai.${valeur.unite}`, { count: valeur.valeur });
  return (
    <fieldset className="champ-formulaire choix-priorite" aria-invalid={code !== undefined}
      aria-describedby={code === undefined ? undefined : `${id}-erreur`}>
      <legend>{t("soutien.champs.priorite")}</legend>
      {PRIORITES.map((priorite) => {
        const niveau = niveauDeService(priorite);
        return (
          <div key={priorite} className="option-priorite">
            <div className="case">
              <input id={`${id}-${priorite}`} type="radio" name={nom} value={priorite} defaultChecked={priorite === valeurInitiale}
                aria-describedby={`${id}-${priorite}-description`} />
              <label htmlFor={`${id}-${priorite}`}>{t(`soutien.priorite.${priorite}`)}</label>
            </div>
            <p id={`${id}-${priorite}-description`}>
              {t(`soutien.categorisation.${priorite}`)} {t("soutien.delais", { priseEnCharge: delai(niveau.priseEnCharge),
                resolution: delai(niveau.resolution) })}
            </p>
          </div>
        );
      })}
      {code !== undefined && <p id={`${id}-erreur`} className="erreur-champ">{t(`commun.erreur.${code}`)}</p>}
    </fieldset>
  );
}
