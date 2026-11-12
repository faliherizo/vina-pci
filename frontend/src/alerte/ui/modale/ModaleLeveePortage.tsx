import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useLeverPortage } from "../../application/cas-utilisation/useCommandesAlerte";
import type { ParametresAlerte } from "../../domaine/modele/Alerte";
import { libelleValeur } from "../../domaine/regle/libelleValeur";

interface Proprietes {
  readonly patient: string;
  readonly portage: string;
  readonly agent: string;
  readonly parametres: ParametresAlerte;
  readonly onFermer: () => void;
}

/** Levée d'un portage (ST-05, règle 6) : fin et motif de fin exigés ; un portage levé l'est définitivement. */
export function ModaleLeveePortage({ patient, portage, agent, parametres, onFermer }: Proprietes) {
  const { t, i18n } = useTranslation();
  const levee = useLeverPortage(patient, portage);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    levee.mutate({ fin: valeurDuChamp(donnees, "fin"), motifFinId: valeurDuChamp(donnees, "motifFinId") }, { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("alerte.portage.lever", { agent })} onFermer={onFermer}>
      {levee.isError && <AlerteErreur erreur={levee.error} />}
      <form onSubmit={soumettre} noValidate>
        <ChampFormulaire libelle={t("alerte.portage.fin")} nom="fin" type="date" erreur={levee.error} />
        <ChampSelection libelle={t("alerte.portage.motifFin")} nom="motifFinId" optionVide={t("alerte.choisir")}
          options={parametres.motifsFin.filter((motif) => motif.estEnVigueur)
            .map((motif) => ({ valeur: motif.id, libelle: libelleValeur(parametres.motifsFin, motif.id, i18n.language) }))}
          erreur={levee.error} />
        <button type="submit" disabled={levee.isPending}>{t("alerte.portage.enregistrerLevee")}</button>
      </form>
    </ModaleDialogue>
  );
}
