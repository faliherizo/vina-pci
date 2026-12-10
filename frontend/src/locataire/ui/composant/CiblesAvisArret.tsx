import { useId, useState } from "react";
import { useTranslation } from "react-i18next";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useRegistreLocataires } from "../../application/cas-utilisation/useLecturesPlateforme";
import { SANS_FILTRES } from "../../domaine/modele/Locataire";

interface Proprietes {
  readonly estTous: boolean;
  readonly choisis: ReadonlySet<string>;
  readonly erreur: unknown;
  readonly onTous: (estTous: boolean) => void;
  readonly onBasculer: (locataire: string) => void;
}

/** Tenants visés par un avis d'arrêt (ST-41, règle 4) : tous, ou ceux cochés dans le registre paginé (choix gardés d'une page à l'autre). */
export function CiblesAvisArret({ estTous, choisis, erreur, onTous, onBasculer }: Proprietes) {
  const { t } = useTranslation();
  const id = useId();
  const [page, setPage] = useState(1);
  const registre = useRegistreLocataires(page, SANS_FILTRES);
  const code = erreur instanceof ErreurApi ? erreur.erreurDuChamp("locataires") : undefined;
  return (
    <fieldset aria-describedby={code === undefined ? undefined : `${id}-erreur`} aria-invalid={code !== undefined}>
      <legend>{t("plateforme.arrets.cibles")}</legend>
      <label className="case"><input type="radio" name="cible" checked={estTous} onChange={() => { onTous(true); }} />{t("plateforme.arrets.tous")}</label>
      <label className="case"><input type="radio" name="cible" checked={!estTous} onChange={() => { onTous(false); }} />{t("plateforme.arrets.designes")}</label>
      {!estTous && registre.data !== undefined && (
        <>
          {registre.data.elements.map((locataire) => (
            <label key={locataire.id} className="case">
              <input type="checkbox" checked={choisis.has(locataire.id)} onChange={() => { onBasculer(locataire.id); }} />{locataire.nom}
            </label>
          ))}
          <Pagination libelle={t("plateforme.arrets.cibles")} page={registre.data.page} totalPages={registre.data.totalPages} onChanger={setPage} />
        </>
      )}
      {code !== undefined && <p id={`${id}-erreur`} className="erreur-champ">{t(`commun.erreur.${code}`)}</p>}
    </fieldset>
  );
}
