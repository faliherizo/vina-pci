import { useState, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { useIndicateurs, useResultat } from "../../application/cas-utilisation/useLecturesAnalytique";
import type { DemandeResultat, InstallationAnalytique } from "../../domaine/modele/Analytique";
import { ResultatIndicateur } from "./ResultatIndicateur";

/** Taux d'un indicateur pour une installation et une période (CA-1) ; aucune requête avant la soumission. */
export function SectionTaux({ installations }: { readonly installations: readonly InstallationAnalytique[] }) {
  const { t, i18n } = useTranslation();
  const indicateurs = useIndicateurs();
  const [demande, setDemande] = useState<DemandeResultat | null>(null);
  const resultat = useResultat(demande);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    setDemande({ indicateurId: valeurDuChamp(donnees, "indicateurId"), installationId: valeurDuChamp(donnees, "installationId"),
      debut: valeurDuChamp(donnees, "debut"), fin: valeurDuChamp(donnees, "fin") });
  };
  return (
    <section aria-labelledby="titre-taux">
      <h2 id="titre-taux">{t("analytique.rapports.taux")}</h2>
      {indicateurs.isError && <AlerteErreur erreur={indicateurs.error} />}
      <form onSubmit={soumettre} noValidate aria-label={t("analytique.rapports.taux")}>
        <ChampSelection libelle={t("analytique.indicateurs.indicateur")} nom="indicateurId" optionVide={t("analytique.choisir")}
          options={(indicateurs.data ?? []).map((indicateur) => ({ valeur: indicateur.id,
            libelle: `${indicateur.code} — ${libelleTraduit(indicateur.libelles, i18n.language, indicateur.code)}` }))} erreur={resultat.error} />
        <ChampSelection libelle={t("analytique.champ.installation")} nom="installationId" optionVide={t("analytique.choisir")}
          options={installations.map((installation) => ({ valeur: installation.id, libelle: `${installation.code} — ${installation.nom}` }))}
          erreur={resultat.error} />
        <ChampFormulaire libelle={t("analytique.champ.debut")} nom="debut" type="date" erreur={resultat.error} />
        <ChampFormulaire libelle={t("analytique.champ.fin")} nom="fin" type="date" erreur={resultat.error} />
        <button type="submit">{t("analytique.rapports.calculer")}</button>
      </form>
      {resultat.isError && <AlerteErreur erreur={resultat.error} />}
      {resultat.isFetching && <p role="status">{t("commun.chargement")}</p>}
      {resultat.data !== undefined && demande !== null
        && <ResultatIndicateur resultat={resultat.data} demande={demande} installations={installations} />}
    </section>
  );
}
