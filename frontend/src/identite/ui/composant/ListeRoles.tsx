import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { NavigationListe } from "../../../commun/ui/composant/NavigationListe";
import { useListePaginee } from "../../../commun/ui/composant/useListePaginee";
import { useRoles } from "../../application/cas-utilisation/useLecturesAcces";
import type { Role } from "../../domaine/modele/Acces";
import { nombreDeFonctionnalites } from "../../domaine/regle/regroupementPermissions";

interface Proprietes {
  readonly onModifier: (role: Role) => void;
  readonly onRetirer: (role: Role) => void;
}

/** Rôles du tenant : étendue de chacun (droits et fonctionnalités), modification et retrait (ST-69). */
export function ListeRoles({ onModifier, onRetirer }: Proprietes) {
  const { t } = useTranslation();
  const roles = useRoles();
  const liste = useListePaginee(roles.data ?? [], (role) => `${role.code} ${role.nom}`);
  if (roles.isPending) return <p role="status">{t("commun.chargement")}</p>;
  if (roles.isError) return <AlerteErreur erreur={roles.error} />;
  if (roles.data.length === 0) return <p>{t("identite.roles.aucun")}</p>;
  return (
    <NavigationListe libelle={t("identite.roles.titre")} liste={liste} total={roles.data.length}>
      <ul aria-label={t("identite.roles.titre")} className="liste-roles">
        {liste.visibles.map((role) => (
          <li key={role.id}>
            <p><strong>{role.nom}</strong> <code>{role.code}</code></p>
            <p>{t("identite.roles.etendue", { droits: role.permissions.length,
              fonctionnalites: nombreDeFonctionnalites(role.permissions) })}</p>
            <div className="actions">
              <button type="button" onClick={() => onModifier(role)}>
                {t("identite.roles.modifier", { nom: role.nom })}
              </button>
              <button type="button" onClick={() => onRetirer(role)}>
                {t("identite.roles.retirer", { nom: role.nom })}
              </button>
            </div>
          </li>
        ))}
      </ul>
    </NavigationListe>
  );
}
