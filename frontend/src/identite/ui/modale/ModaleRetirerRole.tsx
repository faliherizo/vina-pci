import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useRetirerRole } from "../../application/cas-utilisation/useCommandesAcces";
import type { Role } from "../../domaine/modele/Acces";

interface Proprietes {
  readonly role: Role;
  readonly onFermer: () => void;
}

/** Confirmation du retrait d'un rôle (ST-69) : refusé tant qu'une attribution le désigne. */
export function ModaleRetirerRole({ role, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const retrait = useRetirerRole();
  return (
    <ModaleDialogue titre={t("identite.roles.retrait.titre", { code: role.code })} onFermer={onFermer}>
      {retrait.isError && <AlerteErreur erreur={retrait.error} />}
      <p>{t("identite.roles.retrait.explication", { nom: role.nom })}</p>
      <div className="actions">
        <button type="button" className="principal" disabled={retrait.isPending}
          onClick={() => retrait.mutate(role.id, { onSuccess: onFermer })}>
          {t("identite.roles.retrait.confirmer")}
        </button>
        <button type="button" onClick={onFermer}>{t("identite.roles.retrait.annuler")}</button>
      </div>
    </ModaleDialogue>
  );
}
