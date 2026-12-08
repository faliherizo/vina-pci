import { useState } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useFileTransmissions } from "../../application/cas-utilisation/useTransmission";
import { FileTransmissions } from "./FileTransmissions";

/** File des transmissions paginée côté serveur, avec son état vide et son erreur. */
export function SectionFile() {
  const { t } = useTranslation();
  const [page, setPage] = useState(1);
  const file = useFileTransmissions(page);
  return (
    <section aria-labelledby="titre-file">
      <h2 id="titre-file">{t("transmission.file.titre")}</h2>
      {file.isError && <AlerteErreur erreur={file.error} />}
      {file.data?.total === 0 && <p>{t("transmission.file.aucune")}</p>}
      {file.data !== undefined && file.data.total > 0 && (
        <>
          <FileTransmissions transmissions={file.data.elements} />
          <Pagination libelle={t("transmission.file.titre")} page={file.data.page} totalPages={file.data.totalPages} onChanger={setPage} />
        </>
      )}
    </section>
  );
}
