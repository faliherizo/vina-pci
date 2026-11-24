import { useState } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useCourbe } from "../../application/cas-utilisation/useLecturesAnalytique";
import type { Courbe, DemandeCourbe, InstallationAnalytique, ParametresAnalytique } from "../../domaine/modele/Analytique";
import { comparerCourbes } from "../../domaine/regle/comparerCourbes";
import { libelleValeur } from "../../domaine/regle/libelleAnalytique";
import { CourbeAnalytique } from "./CourbeAnalytique";
import { FormulaireCourbe, type DemandeComparee } from "./FormulaireCourbe";
import { TableauComparaison } from "./TableauComparaison";

interface Proprietes {
  readonly installations: readonly InstallationAnalytique[];
  readonly parametres: ParametresAnalytique;
}

/** Même période, même installation et même pas que la courbe demandée, pour le programme comparé ; aucune sans programme comparé. */
function demandeComparee(demande: DemandeComparee | null): DemandeCourbe | null {
  if (demande === null || demande.programmeCompareId === "") return null;
  return { ...demande.courbe, programmeId: demande.programmeCompareId };
}

interface ProprietesResultats {
  readonly courbe: Courbe | undefined;
  readonly comparee: Courbe | undefined;
  readonly installations: readonly InstallationAnalytique[];
  readonly libelle: (programme: string) => string;
}

function ResultatsCourbe({ courbe, comparee, installations, libelle }: ProprietesResultats) {
  if (courbe === undefined) return null;
  return (
    <>
      <CourbeAnalytique courbe={courbe} installations={installations} />
      {comparee !== undefined && (
        <TableauComparaison points={comparerCourbes(courbe, comparee)} granularite={courbe.granularite}
          programme={libelle(courbe.programmeId)} programmeCompare={libelle(comparee.programmeId)} />
      )}
    </>
  );
}

/**
 * Courbe épidémique d'un programme sur une installation ou toute la portée (CA-4), par jour ou par semaine, et sa comparaison
 * facultative à la courbe d'un second programme sur la même période (A.7.4).
 */
export function SectionCourbe({ installations, parametres }: Proprietes) {
  const { t, i18n } = useTranslation();
  const [demande, setDemande] = useState<DemandeComparee | null>(null);
  const courbe = useCourbe(demande?.courbe ?? null);
  const comparee = useCourbe(demandeComparee(demande));
  const erreur = courbe.error ?? comparee.error;
  return (
    <section aria-labelledby="titre-courbe">
      <h2 id="titre-courbe">{t("analytique.rapports.courbe")}</h2>
      <FormulaireCourbe installations={installations} parametres={parametres} erreur={courbe.error} onTracer={setDemande} />
      {erreur !== null && <AlerteErreur erreur={erreur} />}
      {(courbe.isFetching || comparee.isFetching) && <p role="status">{t("commun.chargement")}</p>}
      <ResultatsCourbe courbe={courbe.data} comparee={comparee.data} installations={installations}
        libelle={(programme) => libelleValeur(parametres.programmes, programme, i18n.language)} />
    </section>
  );
}
