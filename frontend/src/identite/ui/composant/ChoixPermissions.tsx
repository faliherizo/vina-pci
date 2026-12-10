import { useId } from "react";
import { useTranslation } from "react-i18next";
import { regrouperParFonctionnalite } from "../../domaine/regle/regroupementPermissions";

interface Proprietes {
  readonly permissions: readonly string[];
  readonly cochees?: readonly string[];
  /** Identifiant du message d'erreur du champ, s'il est affiché. */
  readonly erreur?: string | undefined;
}

/** Codes des cases « permissions » cochées d'un formulaire soumis. */
export function permissionsCochees(donnees: FormData): readonly string[] {
  return donnees.getAll("permissions").filter((valeur): valeur is string => typeof valeur === "string");
}

/**
 * Permissions définies par le logiciel, une case par permission et un groupe par fonctionnalité (ST-69) : le libellé en clair
 * nomme la case, le code affiché pour le support la décrit. Une permission sans libellé s'affiche par son code.
 */
export function ChoixPermissions({ permissions, cochees = [], erreur }: Proprietes) {
  const { t } = useTranslation();
  const id = useId();
  return (
    <fieldset className="choix-permissions" aria-describedby={erreur}>
      <legend>{t("identite.roles.permissions")}</legend>
      {regrouperParFonctionnalite(permissions).map((groupe) => (
        <fieldset key={groupe.fonctionnalite} className="fonctionnalite">
          <legend>{t(`identite.fonctionnalites.${groupe.fonctionnalite}`, { defaultValue: groupe.fonctionnalite })}</legend>
          {groupe.permissions.map((permission) => (
            <div key={permission} className="permission">
              <label className="case">
                <input type="checkbox" name="permissions" value={permission} defaultChecked={cochees.includes(permission)}
                  aria-describedby={`${id}-${permission}`} />
                {t(`identite.permissions.${permission}`, { defaultValue: permission })}
              </label>
              <code id={`${id}-${permission}`}>{permission}</code>
            </div>
          ))}
        </fieldset>
      ))}
    </fieldset>
  );
}
