import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useDefinirSeuilNosocomial } from "../../application/cas-utilisation/useCommandesSurveillance";

interface Proprietes {
  readonly seuil: number | null;
  readonly onFermer: () => void;
}

/** Seuil d'acquisition nosocomiale (ST-17, règle 4) : de 1 à 720 heures ; vide, les nouveaux cas restent indéterminés. */
export function ModaleSeuilAcquisition({ seuil, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const definition = useDefinirSeuilNosocomial();
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    definition.mutate(valeurDuChamp(new FormData(evenement.currentTarget), "seuilNosocomialHeures"), { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("surveillance.acquisition.titre")} onFermer={onFermer}>
      {definition.isError && <AlerteErreur erreur={definition.error} />}
      <form onSubmit={soumettre} noValidate>
        <ChampFormulaire libelle={t("surveillance.acquisition.seuil")} nom="seuilNosocomialHeures" type="number"
          aide={t("surveillance.acquisition.aide")} valeurInitiale={seuil === null ? "" : String(seuil)} erreur={definition.error} />
        <button type="submit" disabled={definition.isPending}>{t("surveillance.acquisition.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}
