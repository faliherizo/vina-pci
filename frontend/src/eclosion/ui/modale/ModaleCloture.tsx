import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useCloturerEclosion } from "../../application/cas-utilisation/useCommandesEclosion";

interface Proprietes {
  readonly eclosion: string;
  readonly numero: string;
  readonly onFermer: () => void;
}

/** Confirmation de clôture (règle 3, CA-3) : la fin ne précède ni le début de l'éclosion ni celui du dernier cas. */
export function ModaleCloture({ eclosion, numero, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const cloture = useCloturerEclosion(eclosion);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    cloture.mutate(valeurDuChamp(new FormData(evenement.currentTarget), "fin"), { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("eclosion.cloture.titre", { numero })} onFermer={onFermer}>
      <p>{t("eclosion.cloture.explication")}</p>
      {cloture.isError && <AlerteErreur erreur={cloture.error} />}
      <form onSubmit={soumettre} noValidate>
        <ChampFormulaire libelle={t("eclosion.cloture.fin")} nom="fin" type="date" erreur={cloture.error} />
        <button type="submit" disabled={cloture.isPending}>{t("eclosion.cloture.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}
