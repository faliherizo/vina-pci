import { useState } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useMesBillets } from "../../application/cas-utilisation/useSoutien";
import { TableauBillets } from "../composant/TableauBillets";

/** « Mes billets » (ST-68, CA-3, UI-96) : les seuls billets de l'utilisateur, paginés par le serveur. */
export function PageMesBillets() {
  const { t } = useTranslation();
  const [page, setPage] = useState(1);
  const billets = useMesBillets(page);
  return (
    <main>
      <h1>{t("soutien.mesBillets.titre")}</h1>
      <p>{t("soutien.mesBillets.explication")}</p>
      {billets.isPending && <p role="status">{t("commun.chargement")}</p>}
      {billets.isError && <AlerteErreur erreur={billets.error} />}
      {billets.data?.total === 0 && <p>{t("soutien.mesBillets.aucun")}</p>}
      {billets.data !== undefined && billets.data.total > 0 && (
        <>
          <TableauBillets legende={t("soutien.mesBillets.titre")} billets={billets.data.elements} racine="/soutien/billets" avecTenant={false} />
          <Pagination libelle={t("soutien.mesBillets.titre")} page={billets.data.page} totalPages={billets.data.totalPages} onChanger={setPage} />
        </>
      )}
    </main>
  );
}
