import { useState } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useFileBillets } from "../../application/cas-utilisation/useBilletsPlateforme";
import type { FiltresBillets as Filtres } from "../../domaine/modele/Billet";
import { FiltresBillets } from "../composant/FiltresBillets";
import { SyntheseBillets } from "../composant/SyntheseBillets";
import { TableauBillets } from "../composant/TableauBillets";

const SANS_FILTRE: Filtres = { priorite: null, statut: null, ouverts: true };

/** File des billets de soutien de la console (ST-68, CA-4, UI-97) : synthèse, filtres, billets de tous les tenants par échéance. */
export function PageBilletsPlateforme() {
  const { t } = useTranslation();
  const [filtres, setFiltres] = useState<Filtres>(SANS_FILTRE);
  const [page, setPage] = useState(1);
  const billets = useFileBillets(filtres, page);
  const filtrer = (nouveaux: Filtres) => { setFiltres(nouveaux); setPage(1); };
  return (
    <main>
      <h1>{t("soutien.file.titre")}</h1>
      <p>{t("soutien.file.explication")}</p>
      <SyntheseBillets />
      <FiltresBillets filtres={filtres} onChanger={filtrer} />
      {billets.isPending && <p role="status">{t("commun.chargement")}</p>}
      {billets.isError && <AlerteErreur erreur={billets.error} />}
      {billets.data?.total === 0 && <p>{t("soutien.file.aucun")}</p>}
      {billets.data !== undefined && billets.data.total > 0 && (
        <>
          <TableauBillets legende={t("soutien.file.legende")} billets={billets.data.elements} racine="/plateforme/billets" avecTenant />
          <Pagination libelle={t("soutien.file.legende")} page={billets.data.page} totalPages={billets.data.totalPages} onChanger={setPage} />
        </>
      )}
    </main>
  );
}
