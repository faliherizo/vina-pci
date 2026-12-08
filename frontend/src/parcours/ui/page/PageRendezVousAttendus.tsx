import { useState } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useRendezVousAttendus } from "../../application/cas-utilisation/useRendezVousAttendus";
import { useInstallationsParcours } from "../../application/cas-utilisation/useSejours";
import { TableauRendezVousAttendus } from "../composant/TableauRendezVousAttendus";

/**
 * Porteurs attendus en clinique (ST-51, UI-92) : rendez-vous à venir reçus d'eRDV pour un porteur ou un usager sous précautions,
 * par date et heure, paginés par le serveur. L'avis « Porteur attendu en clinique » mène ici. Lecture seule.
 */
export function PageRendezVousAttendus() {
  const { t } = useTranslation();
  const [page, setPage] = useState(1);
  const attendus = useRendezVousAttendus(page);
  const installations = useInstallationsParcours();
  return (
    <main>
      <h1>{t("parcours.rendezVousAttendus.titre")}</h1>
      <p>{t("parcours.rendezVousAttendus.explication")}</p>
      {attendus.isPending && <p role="status">{t("commun.chargement")}</p>}
      {attendus.isError && <AlerteErreur erreur={attendus.error} />}
      {attendus.isSuccess && attendus.data.total === 0 && <p role="status">{t("parcours.rendezVousAttendus.aucun")}</p>}
      {attendus.isSuccess && attendus.data.total > 0 && (
        <>
          <p role="status">{t("parcours.rendezVousAttendus.total", { count: attendus.data.total })}</p>
          <TableauRendezVousAttendus rendezVous={attendus.data.elements} installations={installations.data ?? []} />
          <Pagination libelle={t("parcours.rendezVousAttendus.titre")} page={attendus.data.page} totalPages={attendus.data.totalPages} onChanger={setPage} />
        </>
      )}
    </main>
  );
}
