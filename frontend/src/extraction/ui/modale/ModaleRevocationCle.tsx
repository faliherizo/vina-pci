import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useRevoquerCle } from "../../application/cas-utilisation/useExtraction";
import type { CleExtraction } from "../../domaine/modele/CleExtraction";

interface Proprietes {
  readonly cle: CleExtraction;
  readonly onFermer: () => void;
}

/** Confirmation de la révocation (ST-45) : la clé cesse d'ouvrir le flux dès la requête suivante ; elle reste dans la liste. */
export function ModaleRevocationCle({ cle, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const revocation = useRevoquerCle(cle.id);
  return (
    <ModaleDialogue titre={t("extraction.revocation.titre")} onFermer={onFermer}>
      {revocation.isError && <AlerteErreur erreur={revocation.error} />}
      <p>{t("extraction.revocation.explication", { libelle: cle.libelle })}</p>
      <button type="button" disabled={revocation.isPending} onClick={() => { revocation.mutate(undefined, { onSuccess: onFermer }); }}>
        {t("extraction.revocation.confirmer")}
      </button>
    </ModaleDialogue>
  );
}
