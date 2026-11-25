import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useRetirerDeces } from "../../application/cas-utilisation/useMortalite";

interface Proprietes {
  readonly patient: string;
  readonly deces: string;
  readonly onFermer: () => void;
}

/** Confirmation du retrait d'une déclaration erronée (ST-22, règle 2, CA-6) : conservée pour la traçabilité, retirée de la fiche et du rapport. */
export function ModaleRetraitDeces({ patient, deces, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const retrait = useRetirerDeces(patient, deces);
  return (
    <ModaleDialogue titre={t("mortalite.retrait.titre")} onFermer={onFermer}>
      {retrait.isError && <AlerteErreur erreur={retrait.error} />}
      <p>{t("mortalite.retrait.explication")}</p>
      <button type="button" disabled={retrait.isPending} onClick={() => { retrait.mutate(undefined, { onSuccess: onFermer }); }}>
        {t("mortalite.retrait.confirmer")}
      </button>
    </ModaleDialogue>
  );
}
