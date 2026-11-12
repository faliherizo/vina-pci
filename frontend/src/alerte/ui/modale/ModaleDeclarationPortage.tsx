import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useDeclarerPortage } from "../../application/cas-utilisation/useCommandesAlerte";
import type { ParametresAlerte } from "../../domaine/modele/Alerte";
import { libelleValeur } from "../../domaine/regle/libelleValeur";

interface Proprietes {
  readonly patient: string;
  readonly parametres: ParametresAlerte;
  readonly onFermer: () => void;
}

/** Déclaration d'un portage (ST-05, règle 5) : seuls les agents en vigueur du catalogue désigné sont proposés. */
export function ModaleDeclarationPortage({ patient, parametres, onFermer }: Proprietes) {
  const { t, i18n } = useTranslation();
  const declaration = useDeclarerPortage(patient);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    declaration.mutate({ agentId: valeurDuChamp(donnees, "agentId"), debut: valeurDuChamp(donnees, "debut") }, { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("alerte.portage.declaration")} onFermer={onFermer}>
      {declaration.isError && <AlerteErreur erreur={declaration.error} />}
      <form onSubmit={soumettre} noValidate>
        <ChampSelection libelle={t("alerte.portage.agent")} nom="agentId" optionVide={t("alerte.choisir")}
          options={parametres.agents.filter((agent) => agent.estEnVigueur)
            .map((agent) => ({ valeur: agent.id, libelle: libelleValeur(parametres.agents, agent.id, i18n.language) }))}
          erreur={declaration.error} />
        <ChampFormulaire libelle={t("alerte.portage.debut")} nom="debut" type="date" erreur={declaration.error} />
        <button type="submit" disabled={declaration.isPending}>{t("alerte.portage.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}
