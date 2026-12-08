import { useState } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useClesExtraction } from "../../application/cas-utilisation/useExtraction";
import type { CleExtraction } from "../../domaine/modele/CleExtraction";
import { TableauCles } from "../composant/TableauCles";
import { ModaleEmissionCle } from "../modale/ModaleEmissionCle";
import { ModaleRevocationCle } from "../modale/ModaleRevocationCle";

interface Proprietes {
  /** Origine du service, pour la requête Power Query (celle de la page par défaut). */
  readonly origine?: string;
}

/**
 * Clés d'extraction de la personne connectée (ST-45, ADR 0049, B.2.5, UI-90) : Excel et Power BI lisent les flux dé-identifiés avec une
 * clé personnelle, révocable et journalisée, plutôt que par un lien ODBC sur la base.
 */
export function PageClesExtraction({ origine = window.location.origin }: Proprietes) {
  const { t } = useTranslation();
  const [page, setPage] = useState(1);
  const [estEnEmission, setEstEnEmission] = useState(false);
  const [aRevoquer, setARevoquer] = useState<CleExtraction | null>(null);
  const cles = useClesExtraction(page);
  return (
    <main>
      <h1>{t("extraction.titre")}</h1>
      <p>{t("extraction.explication")}</p>
      <p className="actions">
        <button type="button" onClick={() => setEstEnEmission(true)}>{t("extraction.emettre")}</button>
      </p>
      {cles.isPending && <p role="status">{t("commun.chargement")}</p>}
      {cles.isError && <AlerteErreur erreur={cles.error} />}
      {cles.data?.total === 0 && <p>{t("extraction.aucune")}</p>}
      {cles.data !== undefined && cles.data.total > 0 && (
        <>
          <TableauCles cles={cles.data.elements} onRevoquer={setARevoquer} />
          <Pagination libelle={t("extraction.titre")} page={cles.data.page} totalPages={cles.data.totalPages} onChanger={setPage} />
        </>
      )}
      {estEnEmission && <ModaleEmissionCle origine={origine} onFermer={() => setEstEnEmission(false)} />}
      {aRevoquer !== null && <ModaleRevocationCle cle={aRevoquer} onFermer={() => setARevoquer(null)} />}
    </main>
  );
}
