import { useState } from "react";
import { useTranslation } from "react-i18next";
import { RangeeIndicateurs } from "../../../commun/ui/composant/Indicateurs";
import { IndicateurEclosionsOuvertes, IndicateurEclosionsRegistre, IndicateurSignaux } from "../composant/IndicateursEclosions";
import { useNavigate } from "react-router";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import {
  useEclosions, useInstallationsEclosion, useParametresEclosion, useSignaux,
} from "../../application/cas-utilisation/useLecturesEclosion";
import type { InstallationEclosion, ParametresEclosion } from "../../domaine/modele/Eclosion";
import { ListeSignaux } from "../composant/ListeSignaux";
import { TableauEclosions } from "../composant/TableauEclosions";
import { ModaleOuvertureEclosion } from "../modale/ModaleOuvertureEclosion";

interface Proprietes {
  readonly parametres: ParametresEclosion;
  readonly installations: readonly InstallationEclosion[];
}

function Registre({ parametres, installations }: Proprietes) {
  const { t } = useTranslation();
  const [page, setPage] = useState(1);
  const [ouvertes, setOuvertes] = useState(false);
  const eclosions = useEclosions(page, ouvertes);
  return (
    <section aria-labelledby="titre-registre">
      <h2 id="titre-registre">{t("eclosion.registre")}</h2>
      <label className="case">
        <input type="checkbox" checked={ouvertes} onChange={(evenement) => { setOuvertes(evenement.currentTarget.checked); setPage(1); }} />
        {` ${t("eclosion.ouvertesSeulement")}`}
      </label>
      {eclosions.isPending && <p role="status">{t("commun.chargement")}</p>}
      {eclosions.isError && <AlerteErreur erreur={eclosions.error} />}
      {eclosions.data !== undefined && (eclosions.data.elements.length === 0 ? <p>{t("eclosion.aucune")}</p> : (
        <>
          <TableauEclosions eclosions={eclosions.data.elements} parametres={parametres} installations={installations} />
          <Pagination libelle={t("eclosion.registre")} page={eclosions.data.page} totalPages={eclosions.data.totalPages} onChanger={setPage} />
        </>
      ))}
    </section>
  );
}

function Contenu({ parametres, installations }: Proprietes) {
  const { t } = useTranslation();
  const naviguer = useNavigate();
  const signaux = useSignaux();
  const [ouverture, setOuverture] = useState<{ readonly lieu: string | null } | null>(null);
  return (
    <>
      <section aria-labelledby="titre-signaux">
        <h2 id="titre-signaux">{t("eclosion.signal.titre")}</h2>
        {signaux.isError && <AlerteErreur erreur={signaux.error} />}
        {signaux.data !== undefined && <ListeSignaux signaux={signaux.data} parametres={parametres} installations={installations}
          onInvestiguer={(signal) => setOuverture({ lieu: signal.installationId })} />}
      </section>
      <button type="button" onClick={() => setOuverture({ lieu: null })}>{t("eclosion.ouverture.titre")}</button>
      <Registre parametres={parametres} installations={installations} />
      {ouverture !== null && <ModaleOuvertureEclosion parametres={parametres} installations={installations} lieuPropose={ouverture.lieu}
        onFermer={() => setOuverture(null)} onOuverte={(id) => { void naviguer(`/eclosions/${encodeURIComponent(id)}`); }} />}
    </>
  );
}

/** Registre des éclosions et signaux de regroupement (ST-06, UI-40) : un signal propose une investigation, jamais d'office. */
export function PageEclosions() {
  const { t } = useTranslation();
  const parametres = useParametresEclosion();
  const installations = useInstallationsEclosion().data ?? [];
  return (
    <main>
      <h1>{t("eclosion.titre")}</h1>
      <p>{t("eclosion.explication")}</p>
      <RangeeIndicateurs libelle={t("eclosion.indicateur.titre")}>
        <IndicateurEclosionsOuvertes />
        <IndicateurSignaux />
        <IndicateurEclosionsRegistre />
      </RangeeIndicateurs>
      {parametres.isPending && <p role="status">{t("commun.chargement")}</p>}
      {parametres.isError && <AlerteErreur erreur={parametres.error} />}
      {parametres.data !== undefined && <Contenu parametres={parametres.data} installations={installations} />}
    </main>
  );
}
