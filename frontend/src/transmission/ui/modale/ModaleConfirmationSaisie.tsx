import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useSaisirTransmission } from "../../application/cas-utilisation/useTransmission";

interface Proprietes {
  readonly transmission: string;
  readonly onFermer: () => void;
}

/**
 * Confirmation d'une saisie manuelle dans SI-SPIN (ST-76, CA-4) : la déclaration est marquée saisie, avec son auteur et son moment,
 * et ne sera jamais envoyée par l'interface.
 */
export function ModaleConfirmationSaisie({ transmission, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const saisie = useSaisirTransmission();
  return (
    <ModaleDialogue titre={t("transmission.aSaisir.confirmer")} onFermer={onFermer}>
      {saisie.isError && <AlerteErreur erreur={saisie.error} />}
      <p>{t("transmission.aSaisir.explicationConfirmation")}</p>
      <div className="actions">
        <button type="button" className="principal" disabled={saisie.isPending} onClick={() => { saisie.mutate(transmission, { onSuccess: onFermer }); }}>
          {t("transmission.aSaisir.marquer")}
        </button>
        <button type="button" onClick={onFermer}>{t("transmission.aSaisir.annuler")}</button>
      </div>
    </ModaleDialogue>
  );
}
