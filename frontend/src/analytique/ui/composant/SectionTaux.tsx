import { useState, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import {
  useExercices, useIndicateurs, useResultat, useVentilation, useVentilationParPeriode,
} from "../../application/cas-utilisation/useLecturesAnalytique";
import type { UseQueryResult } from "@tanstack/react-query";
import type {
  AxeVentilation, DemandeResultat, DemandeVentilation, InstallationAnalytique, VentilationParPeriode,
} from "../../domaine/modele/Analytique";
import { AXES_VENTILATION } from "../../domaine/regle/libelleAnalytique";
import { ResultatIndicateur } from "./ResultatIndicateur";
import { TableauTauxVentiles } from "./TableauTauxVentiles";
import { TableauVentilationParPeriode } from "./TableauVentilationParPeriode";

interface Saisie {
  readonly globale: DemandeResultat | null;
  readonly ventilee: DemandeVentilation | null;
  readonly croisee: DemandeVentilation | null;
}

/**
 * Demande saisie : sans axe, le taux global (ST-08) ; avec un axe, le taux ventilé (ST-16 b) ou, la case cochée, la ventilation
 * croisée avec les périodes de l'exercice (ST-27).
 */
function demandeSaisie(donnees: FormData): Saisie {
  const demande = { indicateurId: valeurDuChamp(donnees, "indicateurId"), installationId: valeurDuChamp(donnees, "installationId"),
    debut: valeurDuChamp(donnees, "debut"), fin: valeurDuChamp(donnees, "fin") };
  const axe = AXES_VENTILATION.find((candidat) => candidat === valeurDuChamp(donnees, "axe"));
  if (axe === undefined) return { globale: demande, ventilee: null, croisee: null };
  const ventilee = { ...demande, axe, exerciceId: valeurDuChamp(donnees, "exerciceId") };
  return donnees.has("croiser") ? { globale: null, ventilee: null, croisee: ventilee } : { globale: null, ventilee, croisee: null };
}

/** Ventilation croisée avec les périodes de l'exercice (ST-27) ; les refus par champ s'affichent sous l'axe et l'exercice. */
function ResultatParPeriode({ croisement }: { readonly croisement: UseQueryResult<VentilationParPeriode> }) {
  const { t } = useTranslation();
  if (croisement.isError) return <AlerteErreur erreur={croisement.error} />;
  if (croisement.data === undefined) return <p role="status">{t("commun.chargement")}</p>;
  return <TableauVentilationParPeriode croisement={croisement.data} />;
}

/** Taux ventilé : le taux global de l'installation sur la période (ou l'exercice) et ses lignes. */
function ResultatVentile({ demande, installations }: { readonly demande: DemandeVentilation;
  readonly installations: readonly InstallationAnalytique[] }) {
  const { t } = useTranslation();
  const ventilation = useVentilation(demande);
  if (ventilation.isError) return <AlerteErreur erreur={ventilation.error} />;
  if (ventilation.data === undefined) return <p role="status">{t("commun.chargement")}</p>;
  const global = ventilation.data.global;
  return (
    <>
      <ResultatIndicateur resultat={global} installations={installations}
        demande={{ indicateurId: demande.indicateurId, installationId: global.installationId ?? "", debut: global.debut, fin: global.fin }} />
      <TableauTauxVentiles ventile={ventilation.data} />
    </>
  );
}

/** Axe de ventilation, exercice (axe période financière, croisement) et croisement ; sans axe, le taux global. */
function ChampsVentilation({ erreur }: { readonly erreur: unknown }) {
  const { t } = useTranslation();
  const exercices = useExercices();
  const axes = AXES_VENTILATION.map((axe: AxeVentilation) => ({ valeur: axe, libelle: t(`analytique.ventilation.axes.${axe}`) }));
  return (
    <>
      <ChampSelection libelle={t("analytique.ventilation.axe")} nom="axe" optionVide={t("analytique.ventilation.sansAxe")} options={axes}
        erreur={erreur} />
      <ChampSelection libelle={t("analytique.ventilation.exercice")} nom="exerciceId" optionVide={t("analytique.ventilation.aucunExercice")}
        options={(exercices.data ?? []).map((exercice) => ({ valeur: exercice.id, libelle: exercice.nom }))} erreur={erreur} />
      <label className="case">
        <input type="checkbox" name="croiser" />
        {` ${t("analytique.ventilation.croiser")}`}
      </label>
    </>
  );
}

/** Installation du taux ; l'option vide (toute la portée) ne vaut que pour l'axe Mission (ST-36). */
function ChampInstallation({ installations, erreur }: { readonly installations: readonly InstallationAnalytique[]; readonly erreur: unknown }) {
  const { t } = useTranslation();
  return (
    <ChampSelection libelle={t("analytique.champ.installation")} nom="installationId" optionVide={t("analytique.ventilation.installationOuPortee")}
      options={installations.map((installation) => ({ valeur: installation.id, libelle: `${installation.code} — ${installation.nom}` }))}
      erreur={erreur} />
  );
}

/** Taux d'un indicateur pour une installation et une période (CA-1), ventilé au besoin (ST-16 b) ; aucune requête avant la soumission. */
export function SectionTaux({ installations }: { readonly installations: readonly InstallationAnalytique[] }) {
  const { t, i18n } = useTranslation();
  const indicateurs = useIndicateurs();
  const [demande, setDemande] = useState<DemandeResultat | null>(null);
  const [ventilee, setVentilee] = useState<DemandeVentilation | null>(null);
  const [croisee, setCroisee] = useState<DemandeVentilation | null>(null);
  const croisement = useVentilationParPeriode(croisee);
  const resultat = useResultat(demande);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const saisie = demandeSaisie(new FormData(evenement.currentTarget));
    setDemande(saisie.globale);
    setVentilee(saisie.ventilee);
    setCroisee(saisie.croisee);
  };
  return (
    <section aria-labelledby="titre-taux">
      <h2 id="titre-taux">{t("analytique.rapports.taux")}</h2>
      {indicateurs.isError && <AlerteErreur erreur={indicateurs.error} />}
      <form onSubmit={soumettre} noValidate aria-label={t("analytique.rapports.taux")}>
        <ChampSelection libelle={t("analytique.indicateurs.indicateur")} nom="indicateurId" optionVide={t("analytique.choisir")}
          options={(indicateurs.data ?? []).map((indicateur) => ({ valeur: indicateur.id,
            libelle: `${indicateur.code} — ${libelleTraduit(indicateur.libelles, i18n.language, indicateur.code)}` }))} erreur={resultat.error} />
        <ChampInstallation installations={installations} erreur={resultat.error} />
        <ChampFormulaire libelle={t("analytique.champ.debut")} nom="debut" type="date" erreur={resultat.error} />
        <ChampFormulaire libelle={t("analytique.champ.fin")} nom="fin" type="date" erreur={resultat.error} />
        <ChampsVentilation erreur={croisement.error} />
        <button type="submit">{t("analytique.rapports.calculer")}</button>
      </form>
      {resultat.isError && <AlerteErreur erreur={resultat.error} />}
      {resultat.isFetching && <p role="status">{t("commun.chargement")}</p>}
      {resultat.data !== undefined && demande !== null
        && <ResultatIndicateur resultat={resultat.data} demande={demande} installations={installations} />}
      {ventilee !== null && <ResultatVentile demande={ventilee} installations={installations} />}
      {croisee !== null && <ResultatParPeriode croisement={croisement} />}
    </section>
  );
}
