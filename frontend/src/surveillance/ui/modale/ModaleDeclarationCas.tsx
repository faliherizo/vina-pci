import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useDeclarerCas } from "../../application/cas-utilisation/useCommandesSurveillance";
import type { InstallationCas, ParametresSurveillance } from "../../domaine/modele/Surveillance";
import { ChampsCas, saisieDuFormulaire } from "../composant/ChampsCas";

interface Proprietes {
  readonly patient: string;
  readonly parametres: ParametresSurveillance;
  readonly installations: readonly InstallationCas[];
  readonly onFermer: () => void;
}

/** Déclaration manuelle d'un cas (ST-02, CA-5 ; EF-002, EF-014) : il naît dans l'état initial du workflow. */
export function ModaleDeclarationCas({ patient, parametres, installations, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const declaration = useDeclarerCas(patient);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    declaration.mutate(saisieDuFormulaire(evenement.currentTarget), { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("surveillance.cas.declaration.titre")} onFermer={onFermer}>
      {declaration.isError && <AlerteErreur erreur={declaration.error} />}
      <form onSubmit={soumettre} noValidate>
        <ChampsCas parametres={parametres} installations={installations} erreur={declaration.error} />
        <button type="submit" disabled={declaration.isPending}>{t("surveillance.cas.declaration.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}
