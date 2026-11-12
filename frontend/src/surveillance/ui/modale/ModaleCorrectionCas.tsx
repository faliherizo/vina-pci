import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useCorrigerCas } from "../../application/cas-utilisation/useCommandesSurveillance";
import type { Cas, InstallationCas, ParametresSurveillance } from "../../domaine/modele/Surveillance";
import { ChampsCas, saisieDuFormulaire } from "../composant/ChampsCas";

interface Proprietes {
  readonly cas: Cas;
  readonly parametres: ParametresSurveillance;
  readonly installations: readonly InstallationCas[];
  readonly onFermer: () => void;
}

/** Correction d'un cas déclaré encore sans décision (ST-02, CA-6) ; la version lue est rappelée (CA-4). */
export function ModaleCorrectionCas({ cas, parametres, installations, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const correction = useCorrigerCas(cas);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    correction.mutate(saisieDuFormulaire(evenement.currentTarget), { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("surveillance.cas.declaration.correction")} onFermer={onFermer}>
      {correction.isError && <AlerteErreur erreur={correction.error} />}
      <form onSubmit={soumettre} noValidate>
        <ChampsCas parametres={parametres} installations={installations} erreur={correction.error}
          initiale={{ programmeId: cas.programmeId, installationId: cas.installationId ?? "", debut: cas.debut }} />
        <button type="submit" disabled={correction.isPending}>{t("surveillance.cas.declaration.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}
