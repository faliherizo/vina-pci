import { useState } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useDureesRetention, useRegistrePurges } from "../../application/cas-utilisation/useRetention";
import { DureesConservation } from "../composant/DureesConservation";
import { RegistrePurges } from "../composant/RegistrePurges";

/** Rétention par catégorie (MT-08 b, UI-47) : durées de conservation fixées par le tenant, puis registre des purges paginé. */
export function PageRetention() {
  const { t } = useTranslation();
  const durees = useDureesRetention();
  const [page, setPage] = useState(1);
  const purges = useRegistrePurges(page);
  return (
    <main>
      <h1>{t("retention.titre")}</h1>
      <p>{t("retention.explication")}</p>
      {durees.isPending && <p role="status">{t("commun.chargement")}</p>}
      {durees.isError && <AlerteErreur erreur={durees.error} />}
      {durees.data !== undefined && <DureesConservation fixees={durees.data} />}
      <section aria-labelledby="titre-registre">
        <h2 id="titre-registre">{t("retention.registre.titre")}</h2>
        {purges.isError && <AlerteErreur erreur={purges.error} />}
        {purges.data?.total === 0 && <p>{t("retention.registre.aucune")}</p>}
        {purges.data !== undefined && purges.data.total > 0 && (
          <>
            <RegistrePurges purges={purges.data.elements} />
            <Pagination page={purges.data.page} totalPages={purges.data.totalPages} onChanger={setPage} />
          </>
        )}
      </section>
    </main>
  );
}
