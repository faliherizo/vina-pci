import { useState } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useFileTransmissions } from "../../application/cas-utilisation/useTransmission";
import { ListeDeclarationsASaisir } from "../composant/ListeDeclarationsASaisir";
import { ModaleConfirmationSaisie } from "../modale/ModaleConfirmationSaisie";

/**
 * Déclarations SI-SPIN à saisir à la main (ST-76, UI-99, réponses E-115 et E-117) : tant que l'interface n'est pas en service, la
 * conseillère reporte chaque déclaration dans SI-SPIN puis la marque saisie ; aucune n'est oubliée ni saisie deux fois.
 */
export function PageDeclarationsASaisir() {
  const { t } = useTranslation();
  const [page, setPage] = useState(1);
  const [aConfirmer, setAConfirmer] = useState<string | null>(null);
  const file = useFileTransmissions(page, "A_SAISIR");
  return (
    <main>
      <h1>{t("transmission.aSaisir.titre")}</h1>
      <p>{t("transmission.aSaisir.explication")}</p>
      {file.isPending && <p role="status">{t("commun.chargement")}</p>}
      {file.isError && <AlerteErreur erreur={file.error} />}
      {file.data?.total === 0 && <p>{t("transmission.aSaisir.aucune")}</p>}
      {file.data !== undefined && file.data.total > 0 && (
        <>
          <ListeDeclarationsASaisir declarations={file.data.elements} onSaisir={setAConfirmer} />
          <Pagination libelle={t("transmission.aSaisir.titre")} page={file.data.page} totalPages={file.data.totalPages} onChanger={setPage} />
        </>
      )}
      {aConfirmer !== null && <ModaleConfirmationSaisie transmission={aConfirmer} onFermer={() => { setAConfirmer(null); }} />}
    </main>
  );
}
