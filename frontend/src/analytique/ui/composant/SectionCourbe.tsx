import { useState, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { useCourbe } from "../../application/cas-utilisation/useLecturesAnalytique";
import type { DemandeCourbe, InstallationAnalytique, ParametresAnalytique } from "../../domaine/modele/Analytique";
import { libelleValeur } from "../../domaine/regle/libelleAnalytique";
import { CourbeAnalytique } from "./CourbeAnalytique";

interface Proprietes {
  readonly installations: readonly InstallationAnalytique[];
  readonly parametres: ParametresAnalytique;
}

/** Courbe épidémique d'un programme sur une installation ou toute la portée (CA-4), par jour ou par semaine. */
export function SectionCourbe({ installations, parametres }: Proprietes) {
  const { t, i18n } = useTranslation();
  const [demande, setDemande] = useState<DemandeCourbe | null>(null);
  const courbe = useCourbe(demande);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    setDemande({ programmeId: valeurDuChamp(donnees, "programmeId"), installationId: valeurDuChamp(donnees, "installationId"),
      debut: valeurDuChamp(donnees, "debut"), fin: valeurDuChamp(donnees, "fin"), granularite: valeurDuChamp(donnees, "granularite") });
  };
  return (
    <section aria-labelledby="titre-courbe">
      <h2 id="titre-courbe">{t("analytique.rapports.courbe")}</h2>
      <form onSubmit={soumettre} noValidate aria-label={t("analytique.rapports.courbe")}>
        <ChampSelection libelle={t("analytique.formule.programme")} nom="programmeId" optionVide={t("analytique.choisir")}
          options={parametres.programmes.map((valeur) => ({ valeur: valeur.id, libelle: libelleValeur(parametres.programmes, valeur.id,
            i18n.language) }))} erreur={courbe.error} />
        <ChampSelection libelle={t("analytique.champ.installation")} nom="installationId" optionVide={t("analytique.toutePortee")}
          options={installations.map((installation) => ({ valeur: installation.id, libelle: `${installation.code} — ${installation.nom}` }))}
          erreur={courbe.error} />
        <ChampFormulaire libelle={t("analytique.champ.debut")} nom="debut" type="date" erreur={courbe.error} />
        <ChampFormulaire libelle={t("analytique.champ.fin")} nom="fin" type="date" erreur={courbe.error} />
        <ChampSelection libelle={t("analytique.courbe.granularite")} nom="granularite" erreur={courbe.error}
          options={[{ valeur: "JOUR", libelle: t("analytique.courbe.pas.JOUR") }, { valeur: "SEMAINE", libelle: t("analytique.courbe.pas.SEMAINE") }]} />
        <button type="submit">{t("analytique.rapports.tracer")}</button>
      </form>
      {courbe.isError && <AlerteErreur erreur={courbe.error} />}
      {courbe.isFetching && <p role="status">{t("commun.chargement")}</p>}
      {courbe.data !== undefined && <CourbeAnalytique courbe={courbe.data} installations={installations} />}
    </section>
  );
}
