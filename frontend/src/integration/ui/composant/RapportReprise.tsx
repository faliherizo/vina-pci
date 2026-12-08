import { useState } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useRejetsReprise } from "../../application/cas-utilisation/useLecturesIntegration";
import type { LigneRejetee, Reprise } from "../../domaine/modele/Integration";
import { useFormatTaux } from "./useFormatTaux";

/** Lignes rejetées : numéro dans le fichier et motif traduit, jamais une valeur du fichier (CA-5). */
function TableauRejets({ lignes }: { readonly lignes: readonly LigneRejetee[] }) {
  const { t } = useTranslation();
  return (
    <table>
      <caption>{t("integration.reprise.rejets")}</caption>
      <thead>
        <tr>
          <th scope="col">{t("integration.reprise.ligne")}</th>
          <th scope="col">{t("integration.reprise.motif")}</th>
        </tr>
      </thead>
      <tbody>
        {lignes.map((ligne) => (
          <tr key={ligne.ligne}>
            <td>{ligne.ligne}</td>
            <td>{t(`commun.erreur.${ligne.code}`, { defaultValue: ligne.code })}</td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}

/** Rapport d'une reprise (ST-47, CA-5, UI-91) : portée appliquée (ST-52), volumes, taux de rejet et lignes rejetées paginées. */
export function RapportReprise({ reprise }: { readonly reprise: Reprise }) {
  const { t, i18n } = useTranslation();
  const formatTaux = useFormatTaux();
  const [page, setPage] = useState(1);
  const rejets = useRejetsReprise(reprise, page);
  const date = new Intl.DateTimeFormat(i18n.language, { dateStyle: "medium", timeStyle: "short" }).format(new Date(reprise.chargeLe));
  const depuis = reprise.depuis === null ? t("integration.reprise.depuisNonConsignee")
    : new Intl.DateTimeFormat(i18n.language, { dateStyle: "medium", timeZone: "UTC" }).format(new Date(reprise.depuis));
  return (
    <section aria-labelledby="titre-rapport-reprise">
      <h2 id="titre-rapport-reprise">{t("integration.reprise.rapport", { date })}</h2>
      <dl>
        <div><dt>{t("integration.reprise.depuis")}</dt><dd>{depuis}</dd></div>
        <div><dt>{t("integration.reprise.agents")}</dt><dd>{reprise.agents.length === 0 ? t("integration.reprise.tousAgents") : reprise.agents.join(", ")}</dd></div>
        <div><dt>{t("integration.reprise.lues")}</dt><dd>{reprise.lues}</dd></div>
        <div><dt>{t("integration.reprise.reprises")}</dt><dd>{reprise.reprises}</dd></div>
        <div><dt>{t("integration.reprise.horsProfondeur")}</dt><dd>{reprise.horsProfondeur}</dd></div>
        <div><dt>{t("integration.reprise.doublons")}</dt><dd>{reprise.doublons}</dd></div>
        <div><dt>{t("integration.reprise.rejetees")}</dt><dd>{reprise.rejetees}</dd></div>
        <div><dt>{t("integration.reprise.tauxRejet")}</dt><dd>{formatTaux(reprise.tauxRejet)}</dd></div>
      </dl>
      {rejets.isError && <AlerteErreur erreur={rejets.error} />}
      {rejets.data !== undefined && (
        <>
          <TableauRejets lignes={rejets.data.elements} />
          <Pagination libelle={t("integration.reprise.rapport", { date })} page={rejets.data.page} totalPages={rejets.data.totalPages} onChanger={setPage} />
        </>
      )}
    </section>
  );
}
