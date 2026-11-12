import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useReviserIndicateur } from "../../application/cas-utilisation/useCommandesAnalytique";
import type { Indicateur, ParametresAnalytique } from "../../domaine/modele/Analytique";
import { ChampsFormule, saisieFormule } from "../composant/ChampsFormule";

interface Proprietes {
  readonly indicateur: Indicateur;
  readonly parametres: ParametresAnalytique;
  readonly onFermer: () => void;
}

/** Révision de la formule (ST-08, CA-5) : une nouvelle version, affichée avec chaque résultat calculé ensuite. */
export function ModaleRevisionIndicateur({ indicateur, parametres, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const revision = useReviserIndicateur(indicateur.id);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    revision.mutate(saisieFormule(new FormData(evenement.currentTarget)), { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("analytique.indicateurs.reviser", { code: indicateur.code })} onFermer={onFermer}>
      {revision.isError && <AlerteErreur erreur={revision.error} />}
      <p>{t("analytique.indicateurs.versionSuivante", { version: indicateur.version + 1 })}</p>
      <form onSubmit={soumettre} noValidate>
        <ChampsFormule parametres={parametres} erreur={revision.error} formule={indicateur.formule} />
        <button type="submit" disabled={revision.isPending}>{t("analytique.indicateurs.enregistrerVersion")}</button>
      </form>
    </ModaleDialogue>
  );
}
