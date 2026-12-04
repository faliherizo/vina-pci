import { useId, useState, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useDefusion } from "../../application/cas-utilisation/useDefusion";

interface Proprietes {
  readonly patient: string;
  readonly fusion: string;
  readonly onFermer: () => void;
}

/** Défusion (ST-38, R-6) : motif obligatoire, consigné avec le pilote ; la modale se ferme une fois la fusion défaite. */
export function ModaleDefusion({ patient, fusion, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const champMotif = useId();
  const [motif, setMotif] = useState("");
  const defusion = useDefusion(patient);
  const codeMotif = defusion.error instanceof ErreurApi ? defusion.error.erreurDuChamp("motif") : undefined;
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    defusion.mutate({ fusion, motif }, { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("patient.fusion.modale.titre")} onFermer={onFermer}>
      <p>{t("patient.fusion.modale.avertissement")}</p>
      <form onSubmit={soumettre}>
        <label htmlFor={champMotif}>{t("patient.fusion.modale.motif")}</label>
        <textarea id={champMotif} value={motif} onChange={(evenement) => setMotif(evenement.target.value)}
          aria-invalid={codeMotif !== undefined} aria-describedby={codeMotif === undefined ? undefined : `${champMotif}-erreur`} />
        {codeMotif !== undefined && <p id={`${champMotif}-erreur`} className="erreur-champ">{t(`commun.erreur.${codeMotif}`)}</p>}
        <button type="submit" disabled={defusion.isPending}>{t("patient.fusion.modale.confirmer")}</button>
      </form>
      {defusion.isError && codeMotif === undefined && <AlerteErreur erreur={defusion.error} />}
    </ModaleDialogue>
  );
}
