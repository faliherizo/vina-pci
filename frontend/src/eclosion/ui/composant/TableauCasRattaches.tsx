import { useState } from "react";
import { TAILLE_PAGE } from "../../../commun/domaine/regle/pagination";
import { useTranslation } from "react-i18next";
import { Link } from "react-router";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import type { CasRattache, InstallationEclosion } from "../../domaine/modele/Eclosion";
import { codeInstallation } from "../../domaine/regle/optionsEclosion";

interface Proprietes {
  readonly cas: readonly CasRattache[];
  readonly installations: readonly InstallationEclosion[];
}

/** Cas rattachés (CA-2), dix par page : date de début, installation, justification et trace ; le patient est un lien, sans nom. */
export function TableauCasRattaches({ cas, installations }: Proprietes) {
  const { t, i18n } = useTranslation();
  const [page, setPage] = useState(1);
  const moment = new Intl.DateTimeFormat(i18n.language, { dateStyle: "short", timeStyle: "short" });
  if (cas.length === 0) return <p>{t("eclosion.cas.aucun")}</p>;
  const totalPages = Math.ceil(cas.length / TAILLE_PAGE);
  const visibles = cas.slice((page - 1) * TAILLE_PAGE, page * TAILLE_PAGE);
  return (
    <>
      <table>
        <caption>{t("eclosion.cas.titre")}</caption>
        <thead>
          <tr>
            <th scope="col">{t("eclosion.cas.debut")}</th>
            <th scope="col">{t("eclosion.colonne.lieux")}</th>
            <th scope="col">{t("eclosion.cas.justification")}</th>
            <th scope="col">{t("eclosion.cas.rattache")}</th>
            <th scope="col">{t("eclosion.cas.patient")}</th>
          </tr>
        </thead>
        <tbody>
          {visibles.map((lien) => (
            <tr key={lien.casId}>
              <td>{lien.debut ?? t("eclosion.cas.illisible")}</td>
              <td>{codeInstallation(installations, lien.installationId)}</td>
              <td>{lien.justification}</td>
              <td>{t("eclosion.cas.par", { par: lien.rattachePar, le: moment.format(new Date(lien.rattacheLe)) })}</td>
              <td>{lien.patientId === null ? "—" : <Link to={`/patients/${encodeURIComponent(lien.patientId)}`}>{t("eclosion.cas.fiche")}</Link>}</td>
            </tr>
          ))}
        </tbody>
      </table>
      {totalPages > 1 && <Pagination libelle={t("eclosion.cas.titre")} page={page} totalPages={totalPages} onChanger={setPage} />}
    </>
  );
}
