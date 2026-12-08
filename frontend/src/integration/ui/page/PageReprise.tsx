import { useState } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useEnregistrerFichier } from "../../../commun/ui/composant/useEnregistrerFichier";
import { useTelechargerGabaritReprise } from "../../application/cas-utilisation/useCommandesIntegration";
import { useReprises } from "../../application/cas-utilisation/useLecturesIntegration";
import type { NatureReprise, Reprise } from "../../domaine/modele/Integration";
import { NATURES_REPRISE } from "../../domaine/regle/descriptionReprise";
import { RapportReprise } from "../composant/RapportReprise";
import { TableauReprises } from "../composant/TableauReprises";
import { ModaleReprise } from "../modale/ModaleReprise";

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
          <Pagination libelle={t("integration.reprise.historique")} page={reprises.data.page} totalPages={reprises.data.totalPages} onChanger={setPage} />
        </>
      )}
    </section>
  );
}

/**
 * Reprise du système maison « Service de protection des infections » (ST-47, ST-48, UI-91, ADR 0050) : gabarit publié de chaque nature,
 * reprise des portages ou des précautions au gabarit ou décrite, rapport des lignes rejetées et historique.
 */
export function PageReprise() {
  const { t } = useTranslation();
  const [ouverte, setOuverte] = useState<NatureReprise | null>(null);
  const [affichee, setAffichee] = useState<Reprise | null>(null);
  const gabarit = useTelechargerGabaritReprise();
  const enregistrer = useEnregistrerFichier();
  return (
    <main>
      <h1>{t("integration.reprise.titre")}</h1>
      <p>{t("integration.reprise.explication")}</p>
      <div className="actions">
        {NATURES_REPRISE.map((nature) => (
          <button key={`gabarit-${nature}`} type="button" disabled={gabarit.isPending}
            onClick={() => { gabarit.mutate(nature, { onSuccess: enregistrer }); }}>
            {t(`integration.reprise.gabarits.${nature}`)}
          </button>
        ))}
        {NATURES_REPRISE.map((nature) => (
          <button key={`reprendre-${nature}`} type="button" className="principal" onClick={() => { setOuverte(nature); }}>
            {t(`integration.reprise.reprendre.${nature}`)}
          </button>
        ))}
      </div>
      {gabarit.isError && <AlerteErreur erreur={gabarit.error} />}
      {ouverte !== null && (
        <ModaleReprise nature={ouverte} onFermer={() => { setOuverte(null); }}
          onReprise={(reprise) => { setAffichee(reprise); setOuverte(null); }} />
      )}
      {affichee !== null && <RapportReprise key={affichee.id} reprise={affichee} />}
      <HistoriqueReprises onAfficher={setAffichee} />
    </main>
  );
}
