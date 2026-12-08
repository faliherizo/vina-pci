import { useState, useMemo } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useComparaisonCourbes } from "../../application/cas-utilisation/useComparaisonCourbes";
import { useCourbe } from "../../application/cas-utilisation/useLecturesAnalytique";
import type {
  ComparaisonCourbes, Courbe, DemandeComparaisonCourbes, DemandeCourbe, InstallationAnalytique, ParametresAnalytique,
} from "../../domaine/modele/Analytique";
import { comparerCourbes } from "../../domaine/regle/comparerCourbes";
import { libelleValeur } from "../../domaine/regle/libelleAnalytique";
import { CourbeAnalytique } from "./CourbeAnalytique";
import { CourbesComparees } from "./CourbesComparees";
import { FormulaireCourbe, type DemandeComparee } from "./FormulaireCourbe";
import { TableauComparaison } from "./TableauComparaison";

interface Proprietes {
  readonly installations: readonly InstallationAnalytique[];
  readonly parametres: ParametresAnalytique;
}

/** Même période, même installation et même pas que la courbe demandée, pour le programme comparé (A.7.4) ; aucune hors de ce mode. */
function demandeComparee(demande: DemandeComparee | null): DemandeCourbe | null {
  if (demande?.mode !== "PROGRAMME" || demande.programmeCompareId === "") return null;
  return { ...demande.courbe, programmeId: demande.programmeCompareId };
}

/** Comparaison calculée par le serveur (ST-35) : l'installation de la courbe (aucune : toute la portée) ou les installations cochées. */
function demandeServeur(demande: DemandeComparee | null): DemandeComparaisonCourbes | null {
  if (demande === null || (demande.mode !== "ANNEE_PRECEDENTE" && demande.mode !== "INSTALLATIONS")) return null;
  const { courbe } = demande;
  const installations = demande.mode === "INSTALLATIONS" ? demande.installationsComparees
    : [courbe.installationId].filter((installation) => installation !== "");
  return { programmeId: courbe.programmeId, mode: demande.mode, installations, debut: courbe.debut, fin: courbe.fin,
    granularite: courbe.granularite };
}

interface ProprietesResultats {
  readonly courbe: Courbe | undefined;
  readonly comparee: Courbe | undefined;
  readonly series: ComparaisonCourbes | undefined;
  readonly installations: readonly InstallationAnalytique[];
  readonly libelle: (programme: string) => string;
}

function ResultatsCourbe({ courbe, comparee, series, installations, libelle }: ProprietesResultats) {
  // Points comparés gardés d'un rendu à l'autre : recréés, ils ramèneraient leur tableau paginé en première page (ST-59).
  const points = useMemo(() => (courbe === undefined || comparee === undefined ? [] : comparerCourbes(courbe, comparee)), [courbe, comparee]);
  if (courbe === undefined) return null;
  return (
    <>
      <CourbeAnalytique courbe={courbe} installations={installations} />
      {comparee !== undefined && (
        <TableauComparaison points={points} granularite={courbe.granularite}
          programme={libelle(courbe.programmeId)} programmeCompare={libelle(comparee.programmeId)} />
      )}
      {series !== undefined && <CourbesComparees comparaison={series} installations={installations} />}
    </>
  );
}

/**
 * Courbe épidémique d'un programme sur une installation ou toute la portée (CA-4), par jour ou par semaine, et sa comparaison
 * facultative : second programme sur la même période (A.7.4), même période l'année précédente ou plusieurs installations (ST-35).
 */
export function SectionCourbe({ installations, parametres }: Proprietes) {
  const { t, i18n } = useTranslation();
  const [demande, setDemande] = useState<DemandeComparee | null>(null);
  const courbe = useCourbe(demande?.courbe ?? null);
  const comparee = useCourbe(demandeComparee(demande));
  const series = useComparaisonCourbes(demandeServeur(demande));
  const erreur = courbe.error ?? comparee.error ?? series.error;
  return (
    <section aria-labelledby="titre-courbe">
      <h2 id="titre-courbe">{t("analytique.rapports.courbe")}</h2>
      <FormulaireCourbe installations={installations} parametres={parametres} erreur={courbe.error ?? series.error} onTracer={setDemande} />
      {erreur !== null && <AlerteErreur erreur={erreur} />}
      {(courbe.isFetching || comparee.isFetching || series.isFetching) && <p role="status">{t("commun.chargement")}</p>}
      <ResultatsCourbe courbe={courbe.data} comparee={comparee.data} series={series.data} installations={installations}
        libelle={(programme) => libelleValeur(parametres.programmes, programme, i18n.language)} />
    </section>
  );
}
