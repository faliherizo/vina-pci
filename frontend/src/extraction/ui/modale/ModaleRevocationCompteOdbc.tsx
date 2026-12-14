import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useRevoquerCompteOdbc } from "../../application/cas-utilisation/useComptesOdbc";
import type { CompteOdbc } from "../../domaine/modele/CompteOdbc";

interface Proprietes {
  readonly compte: CompteOdbc;
  readonly onFermer: () => void;
}

/** Confirmation de la révocation (ST-74) : la connexion du compte est aussitôt refusée et il quitte la liste. */
export function ModaleRevocationCompteOdbc({ compte, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const revocation = useRevoquerCompteOdbc(compte.nom);
  return (
    <ModaleDialogue titre={t("comptesOdbc.revocation.titre")} onFermer={onFermer}>
      {revocation.isError && <AlerteErreur erreur={revocation.error} />}
      <p>{t("comptesOdbc.revocation.explication", { libelle: compte.libelle })}</p>
      <button type="button" disabled={revocation.isPending} onClick={() => { revocation.mutate(undefined, { onSuccess: onFermer }); }}>
        {t("comptesOdbc.revocation.confirmer")}
      </button>
    </ModaleDialogue>
  );
}
