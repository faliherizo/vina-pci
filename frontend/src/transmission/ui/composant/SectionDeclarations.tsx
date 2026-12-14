import { useState } from "react";
import { useTranslation } from "react-i18next";
import { pageExistante } from "../../../commun/domaine/regle/pagination";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useFileTransmissions } from "../../application/cas-utilisation/useTransmission";
import { ListeDeclarationsASaisir } from "./ListeDeclarationsASaisir";

interface Proprietes {
  /** « À saisir » (mode manuel) ou « en exception » (refusée par SI-SPIN) : les deux se saisissent à la main (ST-76). */
  readonly statut: "A_SAISIR" | "EXCEPTION";
  readonly onSaisir: (transmission: string) => void;
}

/**
 * Déclarations SI-SPIN d'un statut, paginées côté serveur. Quand la saisie retire le dernier élément d'une page, la section revient
 * à la dernière page qui existe encore plutôt que d'afficher une page vide.
 */
export function SectionDeclarations({ statut, onSaisir }: Proprietes) {
  const { t } = useTranslation();
  const [page, setPage] = useState(1);
  const file = useFileTransmissions(page, { statut, destination: "SI_SPIN" });
  const existante = file.data === undefined ? page : pageExistante(page, file.data.totalPages);
  if (existante !== page) {
    // Ajustement pendant le rendu (et non dans un effet) : la page vide n'est jamais peinte.
    setPage(existante);
  }
  const titre = `titre-declarations-${statut}`;
  return (
    <section aria-labelledby={titre}>
      <h2 id={titre}>{t(`transmission.aSaisir.section.${statut}.titre`)}</h2>
      {file.isError && <AlerteErreur erreur={file.error} />}
      {file.data?.total === 0 && <p>{t(`transmission.aSaisir.section.${statut}.aucune`)}</p>}
      {file.data !== undefined && file.data.total > 0 && (
        <>
          <ListeDeclarationsASaisir legende={t(`transmission.aSaisir.section.${statut}.tableau`)} declarations={file.data.elements}
            avecMotif={statut === "EXCEPTION"} onSaisir={onSaisir} />
          <Pagination libelle={t(`transmission.aSaisir.section.${statut}.titre`)} page={file.data.page} totalPages={file.data.totalPages}
            onChanger={setPage} />
        </>
      )}
    </section>
  );
}
