import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useMettreSousSuivi } from "../../application/cas-utilisation/useCommandesAlerte";
import type { ParametresAlerte } from "../../domaine/modele/Alerte";
import { libelleValeur } from "../../domaine/regle/libelleValeur";

interface Proprietes {
  readonly patients: readonly string[];
  readonly parametres: ParametresAlerte;
  readonly onSuivis: (crees: number) => void;
  readonly onFermer: () => void;
}

/** Mise sous suivi des contacts choisis (ST-17, règle 3) : un portage de l'agent choisi pour chacun, validé comme une déclaration. */
export function ModaleSuiviContacts({ patients, parametres, onSuivis, onFermer }: Proprietes) {
  const { t, i18n } = useTranslation();
  const suivi = useMettreSousSuivi();
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    suivi.mutate({ patients, agentId: valeurDuChamp(donnees, "agentId"), debut: valeurDuChamp(donnees, "debut") }, { onSuccess: onSuivis });
  };
  return (
    <ModaleDialogue titre={t("alerte.contact.suivi", { count: patients.length })} onFermer={onFermer}>
      {suivi.isError && <AlerteErreur erreur={suivi.error} />}
      <form onSubmit={soumettre} noValidate>
        <ChampSelection libelle={t("alerte.portage.agent")} nom="agentId" optionVide={t("alerte.choisir")}
          options={parametres.agents.filter((agent) => agent.estEnVigueur)
            .map((agent) => ({ valeur: agent.id, libelle: libelleValeur(parametres.agents, agent.id, i18n.language) }))}
          erreur={suivi.error} />
        <ChampFormulaire libelle={t("alerte.portage.debut")} nom="debut" type="date" erreur={suivi.error} />
        <button type="submit" disabled={suivi.isPending}>{t("alerte.contact.confirmerSuivi")}</button>
      </form>
    </ModaleDialogue>
  );
}
