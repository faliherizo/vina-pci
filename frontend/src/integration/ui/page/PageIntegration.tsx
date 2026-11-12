import { useState } from "react";
import { useTranslation } from "react-i18next";
import { RangeeIndicateurs } from "../../../commun/ui/composant/Indicateurs";
import { IndicateurConnecteursActifs, IndicateurExceptions } from "../composant/IndicateursIntegration";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useChangerEtatConnecteur } from "../../application/cas-utilisation/useCommandesIntegration";
import { useConnecteurs, useExceptions } from "../../application/cas-utilisation/useLecturesIntegration";
import type { Connecteur } from "../../domaine/modele/Integration";
import { TableauConnecteurs } from "../composant/TableauConnecteurs";
import { TableauExceptions } from "../composant/TableauExceptions";
import { ModaleNouveauConnecteur } from "../modale/ModaleNouveauConnecteur";

/** Connecteurs du tenant, avec désactivation et réactivation. */
function ListeConnecteurs() {
  const { t } = useTranslation();
  const connecteurs = useConnecteurs();
  const etat = useChangerEtatConnecteur();
  if (connecteurs.isPending) return <p role="status">{t("commun.chargement")}</p>;
  if (connecteurs.isError) return <AlerteErreur erreur={connecteurs.error} />;
  if (connecteurs.data.length === 0) return <p>{t("integration.connecteurs.aucun")}</p>;
  return (
    <>
      {etat.isError && <AlerteErreur erreur={etat.error} />}
      <TableauConnecteurs connecteurs={connecteurs.data}
        onChangerEtat={(connecteur: Connecteur) => etat.mutate({ connecteur: connecteur.id, actif: !connecteur.estActif })} />
    </>
  );
}

/** File des messages en exception, paginée côté serveur (UI-23). */
function ListeExceptions() {
  const { t } = useTranslation();
  const [page, setPage] = useState(1);
  const exceptions = useExceptions(page);
  const connecteurs = useConnecteurs().data ?? [];
  if (exceptions.isPending) return <p role="status">{t("commun.chargement")}</p>;
  if (exceptions.isError) return <AlerteErreur erreur={exceptions.error} />;
  if (exceptions.data.elements.length === 0) return <p>{t("integration.exceptions.aucune")}</p>;
  return (
    <>
      <TableauExceptions messages={exceptions.data.elements} connecteurs={connecteurs} />
      <Pagination page={exceptions.data.page} totalPages={exceptions.data.totalPages} onChanger={setPage} />
    </>
  );
}

/** Intégration des systèmes sources (ST-01, UI-29 et UI-23) : connecteurs et messages en exception. */
export function PageIntegration() {
  const { t } = useTranslation();
  const [estCreation, setEstCreation] = useState(false);
  return (
    <main>
      <h1>{t("integration.titre")}</h1>
      <RangeeIndicateurs libelle={t("integration.indicateur.titre")}>
        <IndicateurConnecteursActifs />
        <IndicateurExceptions />
      </RangeeIndicateurs>
      <section aria-labelledby="titre-connecteurs">
        <h2 id="titre-connecteurs">{t("integration.connecteurs.titre")}</h2>
        <button type="button" onClick={() => setEstCreation(true)}>{t("integration.connecteurs.nouveau")}</button>
        <ListeConnecteurs />
      </section>
      <section aria-labelledby="titre-exceptions">
        <h2 id="titre-exceptions">{t("integration.exceptions.titre")}</h2>
        <p>{t("integration.exceptions.aide")}</p>
        <ListeExceptions />
      </section>
      {estCreation && <ModaleNouveauConnecteur onFermer={() => setEstCreation(false)} />}
    </main>
  );
}
