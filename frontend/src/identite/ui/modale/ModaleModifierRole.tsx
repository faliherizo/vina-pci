import { useId, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useModifierRole } from "../../application/cas-utilisation/useCommandesAcces";
import { usePermissions } from "../../application/cas-utilisation/useLecturesAcces";
import type { Role } from "../../domaine/modele/Acces";
import { ChoixPermissions, permissionsCochees } from "../composant/ChoixPermissions";

interface Proprietes {
  readonly role: Role;
  readonly onFermer: () => void;
}

/**
 * Redéfinition d'un rôle (ST-69) : nom et permissions, le code est immuable. L'effet est immédiat pour ses détenteurs ; un
 * administrateur ne modifie pas un rôle qu'il détient (ADR 0062).
 */
export function ModaleModifierRole({ role, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const id = useId();
  const permissions = usePermissions();
  const modification = useModifierRole(role.id);
  const code = modification.error instanceof ErreurApi ? modification.error.erreurDuChamp("permissions") : undefined;
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    modification.mutate({ nom: valeurDuChamp(donnees, "nom"), permissions: permissionsCochees(donnees) }, { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("identite.roles.modification.titre", { code: role.code })} onFermer={onFermer}>
      {modification.isError && <AlerteErreur erreur={modification.error} />}
      <p>{t("identite.roles.modification.effet")}</p>
      <form onSubmit={soumettre} noValidate>
        <ChampFormulaire libelle={t("identite.champ.nom")} nom="nom" erreur={modification.error} valeurInitiale={role.nom} />
        {permissions.isError && <AlerteErreur erreur={permissions.error} />}
        {permissions.isSuccess && (
          <ChoixPermissions permissions={permissions.data} cochees={role.permissions}
            erreur={code === undefined ? undefined : `${id}-erreur`} />
        )}
        {code !== undefined && <p id={`${id}-erreur`} className="erreur-champ">{t(`commun.erreur.${code}`)}</p>}
        <button type="submit" disabled={modification.isPending || !permissions.isSuccess}>
          {t("identite.roles.modification.enregistrer")}
        </button>
      </form>
    </ModaleDialogue>
  );
}
