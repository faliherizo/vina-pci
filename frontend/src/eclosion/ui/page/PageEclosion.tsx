import { useState } from "react";
import { useTranslation } from "react-i18next";
import { Link, useParams } from "react-router";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useEclosion, useInstallationsEclosion, useParametresEclosion } from "../../application/cas-utilisation/useLecturesEclosion";
import type { DetailEclosion, InstallationEclosion, ParametresEclosion } from "../../domaine/modele/Eclosion";
import { libelleValeur } from "../../domaine/regle/libelleValeur";
import { CourbeEpidemique } from "../composant/CourbeEpidemique";
import { LigneDuTemps } from "../composant/LigneDuTemps";
import { codeInstallation } from "../../domaine/regle/optionsEclosion";
import { TableauCasRattaches } from "../composant/TableauCasRattaches";
import { ModaleCloture } from "../modale/ModaleCloture";
import { ModalePerimetre } from "../modale/ModalePerimetre";
import { ModaleRattachement } from "../modale/ModaleRattachement";

type Modale = "rattachement" | "perimetre" | "cloture" | null;

interface Proprietes {
  readonly detail: DetailEclosion;
  readonly parametres: ParametresEclosion;
  readonly installations: readonly InstallationEclosion[];
}

function Resume({ detail, parametres, installations }: Proprietes) {
  const { t, i18n } = useTranslation();
  const { eclosion } = detail;
  return (
    <dl>
      <div><dt>{t("eclosion.colonne.categorie")}</dt><dd>{libelleValeur(parametres.categories, eclosion.categorieId, i18n.language)}</dd></div>
      <div><dt>{t("eclosion.colonne.agent")}</dt>
        <dd>{eclosion.agentId === null ? t("eclosion.agentInconnu") : libelleValeur(parametres.agents, eclosion.agentId, i18n.language)}</dd></div>
      <div><dt>{t("eclosion.colonne.lieux")}</dt><dd>{eclosion.lieux.map((lieu) => codeInstallation(installations, lieu)).join(", ")}</dd></div>
      <div><dt>{t("eclosion.mesures")}</dt>
        <dd>{detail.mesures.length === 0 ? t("eclosion.aucuneMesure")
          : detail.mesures.map((mesure) => libelleValeur(parametres.mesures, mesure, i18n.language)).join(", ")}</dd></div>
      <div><dt>{t("eclosion.colonne.periode")}</dt>
        <dd>{eclosion.fin === null ? t("eclosion.ouverteDepuis", { debut: eclosion.debut }) : t("eclosion.periode", { debut: eclosion.debut, fin: eclosion.fin })}</dd></div>
      <div><dt>{t("eclosion.ouvertePar")}</dt><dd>{detail.ouvertePar}</dd></div>
      {detail.reprisDe !== null && (
        <div><dt>{t("eclosion.origine")}</dt><dd>{t("eclosion.reprisDe", { systeme: detail.reprisDe })}</dd></div>
      )}
    </dl>
  );
}

function Fiche({ detail, parametres, installations }: Proprietes) {
  const { t } = useTranslation();
  const [modale, setModale] = useState<Modale>(null);
  const fermer = () => setModale(null);
  const estOuverte = detail.eclosion.fin === null;
  return (
    <>
      <h1>{t("eclosion.fiche", { numero: detail.eclosion.numero })}</h1>
      <p><Link to="/eclosions">{t("eclosion.retour")}</Link></p>
      <Resume detail={detail} parametres={parametres} installations={installations} />
      {estOuverte && (
        <div className="actions">
          <button type="button" onClick={() => setModale("rattachement")}>{t("eclosion.rattachement.titre")}</button>
          <button type="button" onClick={() => setModale("perimetre")}>{t("eclosion.perimetre.titre")}</button>
          <button type="button" onClick={() => setModale("cloture")}>{t("eclosion.cloture.action")}</button>
        </div>
      )}
      <section aria-labelledby="titre-ligne"><h2 id="titre-ligne">{t("eclosion.ligneDuTemps")}</h2><LigneDuTemps detail={detail} /></section>
      <section aria-labelledby="titre-courbe"><h2 id="titre-courbe">{t("eclosion.courbe.titre")}</h2><CourbeEpidemique points={detail.courbe} /></section>
      <section aria-labelledby="titre-cas"><h2 id="titre-cas">{t("eclosion.cas.titre")}</h2>
        <TableauCasRattaches cas={detail.cas} installations={installations} /></section>
      {modale === "rattachement" && <ModaleRattachement detail={detail} parametres={parametres} installations={installations} onFermer={fermer} />}
      {modale === "perimetre" && <ModalePerimetre detail={detail} parametres={parametres} installations={installations} onFermer={fermer} />}
      {modale === "cloture" && <ModaleCloture eclosion={detail.eclosion.id} numero={detail.eclosion.numero} onFermer={fermer} />}
    </>
  );
}

/** Fiche d'une éclosion (ST-06, CA-2 à CA-4, UI-40) : résumé, ligne du temps, courbe épidémique, cas rattachés et suivi. */
export function PageEclosion() {
  const { t } = useTranslation();
  const { id = "" } = useParams();
  const detail = useEclosion(id);
  const parametres = useParametresEclosion();
  const installations = useInstallationsEclosion().data ?? [];
  const erreur = detail.error ?? parametres.error;
  return (
    <main>
      {(detail.isPending || parametres.isPending) && erreur === null && <p role="status">{t("commun.chargement")}</p>}
      {erreur !== null && <AlerteErreur erreur={erreur} />}
      {detail.data !== undefined && parametres.data !== undefined
        && <Fiche detail={detail.data} parametres={parametres.data} installations={installations} />}
    </main>
  );
}
