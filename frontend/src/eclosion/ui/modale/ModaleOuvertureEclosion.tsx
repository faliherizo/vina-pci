import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useOuvrirEclosion } from "../../application/cas-utilisation/useCommandesEclosion";
import type { InstallationEclosion, ParametresEclosion } from "../../domaine/modele/Eclosion";
import { CasesACocher } from "../composant/CasesACocher";
import { optionsInstallations, optionsValeurs } from "../../domaine/regle/optionsEclosion";

interface Proprietes {
  readonly parametres: ParametresEclosion;
  readonly installations: readonly InstallationEclosion[];
  /** Lieu proposé par le signal investigué (vide : aucun). */
  readonly lieuPropose: string | null;
  readonly onOuverte: (id: string) => void;
  readonly onFermer: () => void;
}

/** Ouverture d'une éclosion (ST-06, règles 1 et 4) : numéro libre, valeurs des catalogues désignés, lieux de la portée. */
export function ModaleOuvertureEclosion({ parametres, installations, lieuPropose, onOuverte, onFermer }: Proprietes) {
  const { t, i18n } = useTranslation();
  const ouverture = useOuvrirEclosion();
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    ouverture.mutate({ numero: valeurDuChamp(donnees, "numero"), categorieId: valeurDuChamp(donnees, "categorieId"),
      agentId: valeurDuChamp(donnees, "agentId"), debut: valeurDuChamp(donnees, "debut"),
      lieux: donnees.getAll("lieux").map(String), mesures: donnees.getAll("mesures").map(String) }, { onSuccess: onOuverte });
  };
  return (
    <ModaleDialogue titre={t("eclosion.ouverture.titre")} onFermer={onFermer}>
      {ouverture.isError && <AlerteErreur erreur={ouverture.error} />}
      <form onSubmit={soumettre} noValidate>
        <ChampFormulaire libelle={t("eclosion.ouverture.numero")} nom="numero" aide={t("eclosion.ouverture.aideNumero")}
          erreur={ouverture.error} />
        <ChampSelection libelle={t("eclosion.colonne.categorie")} nom="categorieId" optionVide={t("eclosion.choisir")}
          options={optionsValeurs(parametres.categories, i18n.language)} erreur={ouverture.error} />
        <ChampSelection libelle={t("eclosion.colonne.agent")} nom="agentId" optionVide={t("eclosion.agentInconnu")}
          options={optionsValeurs(parametres.agents, i18n.language)} erreur={ouverture.error} />
        <ChampFormulaire libelle={t("eclosion.ouverture.debut")} nom="debut" type="date" erreur={ouverture.error} />
        <CasesACocher legende={t("eclosion.colonne.lieux")} nom="lieux" options={optionsInstallations(installations)}
          cochees={lieuPropose === null ? [] : [lieuPropose]} erreur={ouverture.error} vide={t("eclosion.aucuneInstallation")} />
        <CasesACocher legende={t("eclosion.mesures")} nom="mesures" options={optionsValeurs(parametres.mesures, i18n.language)}
          cochees={[]} erreur={ouverture.error} vide={t("eclosion.aucuneValeur")} />
        <button type="submit" disabled={ouverture.isPending}>{t("eclosion.ouverture.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}
