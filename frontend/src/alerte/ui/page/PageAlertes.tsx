import { useState } from "react";
import { useTranslation } from "react-i18next";
import { RangeeIndicateurs } from "../../../commun/ui/composant/Indicateurs";
import { IndicateurAlertesATraiter, IndicateurAlertesEmises } from "../composant/IndicateursAlertes";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useAccuser } from "../../application/cas-utilisation/useCommandesAlerte";
import { useAlertes, useInstallationsAlerte, useParametresAlerte } from "../../application/cas-utilisation/useLecturesAlerte";
import type { InstallationAlerte, ParametresAlerte } from "../../domaine/modele/Alerte";
import { TableauAlertes } from "../composant/TableauAlertes";

interface Proprietes {
  readonly parametres: ParametresAlerte;
  readonly installations: readonly InstallationAlerte[];
  readonly enAttente: boolean;
}

function File({ parametres, installations, enAttente }: Proprietes) {
  const { t } = useTranslation();
  const [page, setPage] = useState(1);
  const alertes = useAlertes(page, enAttente);
  const accuse = useAccuser();
  if (alertes.isPending) return <p role="status">{t("commun.chargement")}</p>;
  if (alertes.isError) return <AlerteErreur erreur={alertes.error} />;
  if (alertes.data.elements.length === 0) return <p>{t(enAttente ? "alerte.aucuneEnAttente" : "alerte.aucune")}</p>;
  return (
    <>
      {accuse.isError && <AlerteErreur erreur={accuse.error} />}
      <TableauAlertes alertes={alertes.data.elements} parametres={parametres} installations={installations}
        onAccuser={(alerte) => accuse.mutate(alerte.id)} />
      <Pagination libelle={t("alerte.titre")} page={alertes.data.page} totalPages={alertes.data.totalPages} onChanger={setPage} />
    </>
  );
}

/** File des alertes porteur de la portée (ST-05, UI-39) : accusé de réception ; l'historique montre aussi les alertes accusées. */
export function PageAlertes() {
  const { t } = useTranslation();
  const parametres = useParametresAlerte();
  const installations = useInstallationsAlerte().data ?? [];
  const [enAttente, setEnAttente] = useState(true);
  return (
    <main>
      <h1>{t("alerte.titre")}</h1>
      <p>{t("alerte.explication")}</p>
      <RangeeIndicateurs libelle={t("alerte.indicateur.titre")}>
        <IndicateurAlertesATraiter />
        <IndicateurAlertesEmises />
      </RangeeIndicateurs>
      <label className="case">
        <input type="checkbox" checked={!enAttente} onChange={(evenement) => setEnAttente(!evenement.currentTarget.checked)} />
        {` ${t("alerte.historique")}`}
      </label>
      {parametres.isPending && <p role="status">{t("commun.chargement")}</p>}
      {parametres.isError && <AlerteErreur erreur={parametres.error} />}
      {parametres.data !== undefined && <File parametres={parametres.data} installations={installations} enAttente={enAttente} />}
    </main>
  );
}
