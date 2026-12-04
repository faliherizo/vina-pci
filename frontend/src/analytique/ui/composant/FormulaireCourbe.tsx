import { useState, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection, type OptionSelection } from "../../../commun/ui/composant/ChampSelection";
import type { DemandeCourbe, InstallationAnalytique, ModeComparaisonCourbe, ParametresAnalytique } from "../../domaine/modele/Analytique";
import { libelleInstallation, libelleValeur } from "../../domaine/regle/libelleAnalytique";
import { ChampInstallationsComparees, ChampModeComparaison, ChampProgrammeCompare } from "./ChampsComparaison";

/** Courbe demandée et sa comparaison facultative : second programme (A.7.4), année précédente ou installations (ST-35). */
export interface DemandeComparee {
  readonly courbe: DemandeCourbe;
  readonly mode: ModeComparaisonCourbe;
  readonly programmeCompareId: string;
  readonly installationsComparees: readonly string[];
}

interface Proprietes {
  readonly installations: readonly InstallationAnalytique[];
  readonly parametres: ParametresAnalytique;
  readonly erreur: unknown;
  readonly onTracer: (demande: DemandeComparee) => void;
}

function lireDemande(donnees: FormData, mode: ModeComparaisonCourbe): DemandeComparee {
  return { mode, programmeCompareId: valeurDuChamp(donnees, "programmeCompareId"),
    installationsComparees: donnees.getAll("installationsComparees").filter((valeur) => typeof valeur === "string"),
    courbe: { programmeId: valeurDuChamp(donnees, "programmeId"), installationId: valeurDuChamp(donnees, "installationId"),
      debut: valeurDuChamp(donnees, "debut"), fin: valeurDuChamp(donnees, "fin"), granularite: valeurDuChamp(donnees, "granularite") } };
}

interface ProprietesChampsMode {
  readonly mode: ModeComparaisonCourbe;
  readonly programmes: readonly OptionSelection[];
  readonly installations: readonly InstallationAnalytique[];
  readonly erreur: unknown;
}

/** Champs propres au mode : programme comparé, ou installations comparées à la place de l'installation unique. */
function ChampsDuMode({ mode, programmes, installations, erreur }: ProprietesChampsMode) {
  const { t } = useTranslation();
  if (mode === "INSTALLATIONS") return <ChampInstallationsComparees installations={installations} erreur={erreur} />;
  return (
    <>
      {mode === "PROGRAMME" && <ChampProgrammeCompare programmes={programmes} />}
      <ChampSelection libelle={t("analytique.champ.installation")} nom="installationId" optionVide={t("analytique.toutePortee")}
        options={installations.map((installation) => ({ valeur: installation.id, libelle: libelleInstallation(installations, installation.id) }))}
        erreur={erreur} />
    </>
  );
}

/** Critères de la courbe épidémique (CA-4) : programme, comparaison, installation(s), période et pas. */
export function FormulaireCourbe({ installations, parametres, erreur, onTracer }: Proprietes) {
  const { t, i18n } = useTranslation();
  const [mode, setMode] = useState<ModeComparaisonCourbe>("AUCUNE");
  const programmes = parametres.programmes.map((valeur) => ({ valeur: valeur.id, libelle: libelleValeur(parametres.programmes, valeur.id,
    i18n.language) }));
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    onTracer(lireDemande(new FormData(evenement.currentTarget), mode));
  };
  return (
    <form onSubmit={soumettre} noValidate aria-label={t("analytique.rapports.courbe")}>
      <ChampSelection libelle={t("analytique.formule.programme")} nom="programmeId" optionVide={t("analytique.choisir")} options={programmes}
        erreur={erreur} />
      <ChampModeComparaison mode={mode} onChanger={setMode} />
      <ChampsDuMode mode={mode} programmes={programmes} installations={installations} erreur={erreur} />
      <ChampFormulaire libelle={t("analytique.champ.debut")} nom="debut" type="date" erreur={erreur} />
      <ChampFormulaire libelle={t("analytique.champ.fin")} nom="fin" type="date" erreur={erreur} />
      <ChampSelection libelle={t("analytique.courbe.granularite")} nom="granularite" erreur={erreur}
        options={[{ valeur: "JOUR", libelle: t("analytique.courbe.pas.JOUR") }, { valeur: "SEMAINE", libelle: t("analytique.courbe.pas.SEMAINE") }]} />
      <button type="submit">{t("analytique.rapports.tracer")}</button>
    </form>
  );
}
