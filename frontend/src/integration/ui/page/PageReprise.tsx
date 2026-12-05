import { useState } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useEnregistrerFichier } from "../../../commun/ui/composant/useEnregistrerFichier";
import { useTelechargerGabaritReprise } from "../../application/cas-utilisation/useCommandesIntegration";
import { useReprises } from "../../application/cas-utilisation/useLecturesIntegration";
import type { Reprise } from "../../domaine/modele/Integration";
import { RapportReprise } from "../composant/RapportReprise";
import { TableauReprises } from "../composant/TableauReprises";
import { ModaleReprisePortages } from "../modale/ModaleReprisePortages";

/** Historique paginé des reprises ; un rapport choisi s'affiche au-dessus. */
function HistoriqueReprises({ onAfficher }: { readonly onAfficher: (reprise: Reprise) => void }) {
  const { t } = useTranslation();
  const [page, setPage] = useState(1);
  const reprises = useReprises(page);
  return (
    <section aria-labelledby="titre-historique-reprises">
      <h2 id="titre-historique-reprises">{t("integration.reprise.historique")}</h2>
      {reprises.isError && <AlerteErreur erreur={reprises.error} />}
      {reprises.data?.total === 0 && <p>{t("integration.reprise.aucune")}</p>}
      {reprises.data !== undefined && reprises.data.total > 0 && (
        <>
          <TableauReprises reprises={reprises.data.elements} onAfficher={onAfficher} />
          <Pagination page={reprises.data.page} totalPages={reprises.data.totalPages} onChanger={setPage} />
        </>
      )}
    </section>
  );
}

/**
 * Reprise du système maison « Service de protection des infections » (ST-47, UI-91, ADR 0050) : gabarit publié, reprise des portages
 * au gabarit ou décrite, rapport des lignes rejetées et historique.
 */
export function PageReprise() {
  const { t } = useTranslation();
  const [estOuverte, setEstOuverte] = useState(false);
  const [affichee, setAffichee] = useState<Reprise | null>(null);
  const gabarit = useTelechargerGabaritReprise();
  const enregistrer = useEnregistrerFichier();
  return (
    <main>
      <h1>{t("integration.reprise.titre")}</h1>
      <p>{t("integration.reprise.explication")}</p>
      <div className="actions">
        <button type="button" disabled={gabarit.isPending} onClick={() => { gabarit.mutate(undefined, { onSuccess: enregistrer }); }}>
          {t("integration.reprise.gabarit")}
        </button>
        <button type="button" className="principal" onClick={() => { setEstOuverte(true); }}>{t("integration.reprise.charger")}</button>
      </div>
      {gabarit.isError && <AlerteErreur erreur={gabarit.error} />}
      {estOuverte && (
        <ModaleReprisePortages onFermer={() => { setEstOuverte(false); }}
          onReprise={(reprise) => { setAffichee(reprise); setEstOuverte(false); }} />
      )}
      {affichee !== null && <RapportReprise key={affichee.id} reprise={affichee} />}
      <HistoriqueReprises onAfficher={setAffichee} />
    </main>
  );
}
