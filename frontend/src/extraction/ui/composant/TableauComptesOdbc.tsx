import { useTranslation } from "react-i18next";
import { PaginationSiLongue } from "../../../commun/ui/composant/PaginationSiLongue";
import { SANS_FILTRE, useListePaginee } from "../../../commun/ui/composant/useListePaginee";
import type { CompteOdbc } from "../../domaine/modele/CompteOdbc";

interface Proprietes {
  readonly comptes: readonly CompteOdbc[];
  readonly onRenouveler: (compte: CompteOdbc) => void;
  readonly onRevoquer: (compte: CompteOdbc) => void;
}

/**
 * Comptes ODBC actifs du tenant, du plus ancien au plus récent (ST-74) : rotation du mot de passe et révocation. Bornée par le plafond,
 * la liste arrive entière ; elle se pagine côté client si elle dépasse une page (ST-58).
 */
export function TableauComptesOdbc({ comptes, onRenouveler, onRevoquer }: Proprietes) {
  const { t, i18n } = useTranslation();
  const moment = new Intl.DateTimeFormat(i18n.language, { dateStyle: "short", timeStyle: "short" });
  const date = (instant: string | null) => (instant === null ? t("comptesOdbc.jamais") : moment.format(new Date(instant)));
  const pages = useListePaginee(comptes, SANS_FILTRE);
  return (
    <>
      <table>
        <caption>{t("comptesOdbc.tableau.titre")}</caption>
        <thead>
          <tr>
            <th scope="col">{t("comptesOdbc.tableau.libelle")}</th>
            <th scope="col">{t("comptesOdbc.tableau.nom")}</th>
            <th scope="col">{t("comptesOdbc.tableau.creeLe")}</th>
            <th scope="col">{t("comptesOdbc.tableau.renouveleLe")}</th>
            <th scope="col">{t("comptesOdbc.tableau.actions")}</th>
          </tr>
        </thead>
        <tbody>
          {pages.visibles.map((compte) => (
            <tr key={compte.nom}>
              <th scope="row">{compte.libelle}</th>
              <td>{compte.nom}</td>
              <td>{date(compte.creeLe)}</td>
              <td>{date(compte.renouveleLe)}</td>
              <td>
                <button type="button" onClick={() => onRenouveler(compte)}>{t("comptesOdbc.renouveler", { libelle: compte.libelle })}</button>
                <button type="button" onClick={() => onRevoquer(compte)}>{t("comptesOdbc.revoquer", { libelle: compte.libelle })}</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      <PaginationSiLongue libelle={t("comptesOdbc.tableau.titre")} liste={pages} />
    </>
  );
}
