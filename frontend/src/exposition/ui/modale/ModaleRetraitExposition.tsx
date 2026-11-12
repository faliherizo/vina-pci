import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useRetirerExposition } from "../../application/cas-utilisation/useCommandesExposition";

interface Proprietes {
  readonly patient: string;
  readonly exposition: string;
  readonly type: string;
  readonly onFermer: () => void;
}

/** Retrait d'une exposition (ST-03 bis, règle 2) : une seule fois, fin non future et postérieure au début. */
export function ModaleRetraitExposition({ patient, exposition, type, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const retrait = useRetirerExposition(patient, exposition);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    retrait.mutate(valeurDuChamp(new FormData(evenement.currentTarget), "fin"), { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("exposition.action.retirer", { type })} onFermer={onFermer}>
      {retrait.isError && <AlerteErreur erreur={retrait.error} />}
      <form onSubmit={soumettre} noValidate>
        <ChampFormulaire libelle={t("exposition.fin")} nom="fin" type="datetime-local" erreur={retrait.error} />
        <button type="submit" disabled={retrait.isPending}>{t("exposition.enregistrerRetrait")}</button>
      </form>
    </ModaleDialogue>
  );
}
