import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import type { DemandeCourbe, InstallationAnalytique, ParametresAnalytique } from "../../domaine/modele/Analytique";
import { libelleValeur } from "../../domaine/regle/libelleAnalytique";

/** Courbe demandée et, facultativement, le programme dont la courbe lui est comparée (A.7.4). */
export interface DemandeComparee {
  readonly courbe: DemandeCourbe;
  readonly programmeCompareId: string;
}

interface Proprietes {
  readonly installations: readonly InstallationAnalytique[];
  readonly parametres: ParametresAnalytique;
  readonly erreur: unknown;
  readonly onTracer: (demande: DemandeComparee) => void;
}

/** Critères de la courbe épidémique (CA-4) : programme, programme comparé facultatif, installation, période et pas. */
export function FormulaireCourbe({ installations, parametres, erreur, onTracer }: Proprietes) {
  const { t, i18n } = useTranslation();
  const programmes = parametres.programmes.map((valeur) => ({ valeur: valeur.id, libelle: libelleValeur(parametres.programmes, valeur.id,
    i18n.language) }));
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    onTracer({ programmeCompareId: valeurDuChamp(donnees, "programmeCompareId"), courbe: { programmeId: valeurDuChamp(donnees, "programmeId"),
      installationId: valeurDuChamp(donnees, "installationId"), debut: valeurDuChamp(donnees, "debut"), fin: valeurDuChamp(donnees, "fin"),
      granularite: valeurDuChamp(donnees, "granularite") } });
  };
  return (
    <form onSubmit={soumettre} noValidate aria-label={t("analytique.rapports.courbe")}>
      <ChampSelection libelle={t("analytique.formule.programme")} nom="programmeId" optionVide={t("analytique.choisir")} options={programmes}
        erreur={erreur} />
      <ChampSelection libelle={t("analytique.courbe.comparaison.programme")} nom="programmeCompareId"
        optionVide={t("analytique.courbe.comparaison.aucune")} options={programmes} erreur={null} />
      <ChampSelection libelle={t("analytique.champ.installation")} nom="installationId" optionVide={t("analytique.toutePortee")}
        options={installations.map((installation) => ({ valeur: installation.id, libelle: `${installation.code} — ${installation.nom}` }))}
        erreur={erreur} />
      <ChampFormulaire libelle={t("analytique.champ.debut")} nom="debut" type="date" erreur={erreur} />
      <ChampFormulaire libelle={t("analytique.champ.fin")} nom="fin" type="date" erreur={erreur} />
      <ChampSelection libelle={t("analytique.courbe.granularite")} nom="granularite" erreur={erreur}
        options={[{ valeur: "JOUR", libelle: t("analytique.courbe.pas.JOUR") }, { valeur: "SEMAINE", libelle: t("analytique.courbe.pas.SEMAINE") }]} />
      <button type="submit">{t("analytique.rapports.tracer")}</button>
    </form>
  );
}
