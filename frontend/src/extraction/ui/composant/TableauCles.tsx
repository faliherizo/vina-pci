import { useTranslation } from "react-i18next";
import type { CleExtraction } from "../../domaine/modele/CleExtraction";

interface Proprietes {
  readonly cles: readonly CleExtraction[];
  readonly onRevoquer: (cle: CleExtraction) => void;
}

/** Clés de la personne, de la plus récente à la plus ancienne (ST-45) : état, échéance, dernière utilisation ; révocation d'une clé active. */
export function TableauCles({ cles, onRevoquer }: Proprietes) {
  const { t, i18n } = useTranslation();
  const moment = new Intl.DateTimeFormat(i18n.language, { dateStyle: "short", timeStyle: "short" });
  const date = (instant: string | null) => (instant === null ? t("extraction.jamais") : moment.format(new Date(instant)));
  return (
    <table>
      <caption>{t("extraction.tableau.titre")}</caption>
      <thead>
        <tr>
          <th scope="col">{t("extraction.tableau.libelle")}</th>
          <th scope="col">{t("extraction.tableau.etat")}</th>
          <th scope="col">{t("extraction.tableau.emiseLe")}</th>
          <th scope="col">{t("extraction.tableau.expireLe")}</th>
          <th scope="col">{t("extraction.tableau.derniereUtilisation")}</th>
          <th scope="col">{t("extraction.tableau.actions")}</th>
        </tr>
      </thead>
      <tbody>
        {cles.map((cle) => (
          <tr key={cle.id}>
            <th scope="row">{cle.libelle}</th>
            <td>{t(`extraction.etat.${cle.etat}`)}</td>
            <td>{date(cle.emiseLe)}</td>
            <td>{date(cle.expireLe)}</td>
            <td>{date(cle.derniereUtilisation)}</td>
            <td>
              {cle.etat === "ACTIVE" && (
                <button type="button" onClick={() => onRevoquer(cle)}>{t("extraction.revoquer", { libelle: cle.libelle })}</button>
              )}
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}
