import { useState } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useLectureAvis, useListeAvis } from "../../application/cas-utilisation/useAvis";
import { ListeAvis } from "../composant/ListeAvis";

/** Avis dans l'application de l'utilisateur (ST-32, UI-82) : seuls ceux de ses permissions ; lecture un à un ou en bloc. */
export function PageAvis() {
  const { t } = useTranslation();
  const [page, setPage] = useState(1);
  const avis = useListeAvis(page);
  const lecture = useLectureAvis();
  return (
    <main>
      <h1>{t("avis.titre")}</h1>
      <p>{t("avis.explication")}</p>
      {avis.isPending && <p role="status">{t("commun.chargement")}</p>}
      {avis.isError && <AlerteErreur erreur={avis.error} />}
      {lecture.isError && <AlerteErreur erreur={lecture.error} />}
      {avis.data?.total === 0 && <p>{t("avis.aucun")}</p>}
      {avis.data !== undefined && avis.data.total > 0 && (
        <>
          <p className="actions">
            <button type="button" disabled={lecture.isPending} onClick={() => lecture.mutate(null)}>{t("avis.toutLire")}</button>
          </p>
          <ListeAvis avis={avis.data.elements} estOccupe={lecture.isPending} onLire={(id) => lecture.mutate(id)} />
          <Pagination libelle={t("avis.titre")} page={avis.data.page} totalPages={avis.data.totalPages} onChanger={setPage} />
        </>
      )}
    </main>
  );
}
