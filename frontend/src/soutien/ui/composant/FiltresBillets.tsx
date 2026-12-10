import { useId } from "react";
import { useTranslation } from "react-i18next";
import { PRIORITES, STATUTS_BILLET, type FiltresBillets as Filtres } from "../../domaine/modele/Billet";
import { prioriteSaisie } from "../../domaine/regle/priorites";

interface Proprietes {
  readonly filtres: Filtres;
  readonly onChanger: (filtres: Filtres) => void;
}

/** Filtres de la file : chaque changement relit la première page (pagination serveur). */
export function FiltresBillets({ filtres, onChanger }: Proprietes) {
  const { t } = useTranslation();
  const id = useId();
  const statut = (valeur: string) => STATUTS_BILLET.find((candidat) => candidat === valeur) ?? null;
  return (
    <fieldset className="champ-formulaire filtres-billets">
      <legend>{t("soutien.filtres.titre")}</legend>
      <div className="champ">
        <label htmlFor={`${id}-priorite`}>{t("soutien.filtres.priorite")}</label>
        <select id={`${id}-priorite`} value={filtres.priorite ?? ""}
          onChange={(evenement) => { onChanger({ ...filtres, priorite: prioriteSaisie(evenement.target.value) }); }}>
          <option value="">{t("soutien.filtres.toutes")}</option>
          {PRIORITES.map((priorite) => <option key={priorite} value={priorite}>{t(`soutien.priorite.${priorite}`)}</option>)}
        </select>
      </div>
      <div className="champ">
        <label htmlFor={`${id}-statut`}>{t("soutien.filtres.statut")}</label>
        <select id={`${id}-statut`} value={filtres.statut ?? ""}
          onChange={(evenement) => { onChanger({ ...filtres, statut: statut(evenement.target.value) }); }}>
          <option value="">{t("soutien.filtres.tous")}</option>
          {STATUTS_BILLET.map((valeur) => <option key={valeur} value={valeur}>{t(`soutien.statut.${valeur}`)}</option>)}
        </select>
      </div>
      <div className="case">
        <input id={`${id}-ouverts`} type="checkbox" checked={filtres.ouverts}
          onChange={(evenement) => { onChanger({ ...filtres, ouverts: evenement.target.checked }); }} />
        <label htmlFor={`${id}-ouverts`}>{t("soutien.filtres.ouverts")}</label>
      </div>
    </fieldset>
  );
}
