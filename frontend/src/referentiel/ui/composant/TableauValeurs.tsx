import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { peutEtreRetiree, type ValeurCatalogue } from "../../domaine/modele/Catalogue";
import { PeriodeEffet } from "./PeriodeEffet";

interface Proprietes {
  readonly valeurs: readonly ValeurCatalogue[];
  readonly onRetirer: (valeur: ValeurCatalogue) => void;
}

/** Valeurs d'un catalogue, retirées comprises (historique) ; seule une valeur non retirée propose « Retirer ». */
export function TableauValeurs({ valeurs, onRetirer }: Proprietes) {
  const { t, i18n } = useTranslation();
  return (
    <table>
      <thead>
        <tr>
          <th scope="col">{t("referentiel.valeurs.colonne.valeur")}</th>
          <th scope="col">{t("referentiel.valeurs.colonne.ordre")}</th>
          <th scope="col">{t("referentiel.valeurs.colonne.periode")}</th>
          <th scope="col">{t("referentiel.valeurs.colonne.etat")}</th>
          <th scope="col">{t("referentiel.valeurs.colonne.actions")}</th>
        </tr>
      </thead>
      <tbody>
        {valeurs.map((valeur) => (
          <tr key={valeur.id}>
            <td>{`${valeur.code} — ${libelleTraduit(valeur.libelles, i18n.language, valeur.code)}`}</td>
            <td>{valeur.ordre}</td>
            <td><PeriodeEffet effetDu={valeur.effetDu} effetAu={valeur.effetAu} /></td>
            <td>{t(valeur.estEnVigueur ? "referentiel.etat.enVigueur" : "referentiel.etat.horsVigueur")}</td>
            <td>
              {peutEtreRetiree(valeur) && (
                <button type="button" onClick={() => onRetirer(valeur)}>
                  {t("referentiel.valeurs.action.retirer", { code: valeur.code })}
                </button>
              )}
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}
