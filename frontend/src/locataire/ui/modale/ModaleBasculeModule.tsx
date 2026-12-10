import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useDefinirModules } from "../../application/cas-utilisation/useCommandesPlateforme";
import { useModulesLocataire } from "../../application/cas-utilisation/useLecturesPlateforme";
import type { LocataireDuModule } from "../../domaine/modele/Locataire";
import { effetBascule } from "../../domaine/regle/effetBascule";

/** Textes selon le sens de la bascule. */
const TEXTES = {
  activer: { titre: "plateforme.bascule.titreActiver", message: "plateforme.bascule.messageActiver",
    entraines: "plateforme.bascule.entrainesActiver", action: "plateforme.bascule.activer" },
  desactiver: { titre: "plateforme.bascule.titreDesactiver", message: "plateforme.bascule.messageDesactiver",
    entraines: "plateforme.bascule.entrainesDesactiver", action: "plateforme.bascule.desactiver" },
} as const;

/** Modules entraînés par les dépendances ; aucun : rien. */
function ModulesEntraines({ codes, annonce }: { readonly codes: readonly string[]; readonly annonce: string }) {
  const { t } = useTranslation();
  if (codes.length === 0) return null;
  return (
    <>
      <p>{annonce}</p>
      <ul>{codes.map((code) => <li key={code}>{t(`plateforme.module.${code}`, { defaultValue: code })}</li>)}</ul>
    </>
  );
}

interface Proprietes {
  readonly module: string;
  readonly locataire: LocataireDuModule;
  readonly onFermer: () => void;
}

/**
 * Confirmation d'une bascule (ST-65, CA-5) : relit les modules du tenant, annonce ceux qu'entraînent les dépendances, puis enregistre par
 * la route de la fiche du tenant (MT-10 a). Un refus du serveur (offre, socle, permission) reste affiché dans la modale.
 */
export function ModaleBasculeModule({ module, locataire, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const modules = useModulesLocataire(locataire.id);
  const definition = useDefinirModules(locataire.id);
  const activer = !locataire.estModuleActif;
  const textes = activer ? TEXTES.activer : TEXTES.desactiver;
  const libelle = t(`plateforme.module.${module}`, { defaultValue: module });
  const effet = modules.data === undefined ? undefined : effetBascule(modules.data, module, activer);

  return (
    <ModaleDialogue titre={t(textes.titre, { module: libelle })} onFermer={onFermer}>
      <p>{t(textes.message, { module: libelle, tenant: `${locataire.nom} (${locataire.code})` })}</p>
      {modules.isPending && <p role="status">{t("commun.chargement")}</p>}
      {modules.isError && <AlerteErreur erreur={modules.error} />}
      <ModulesEntraines codes={effet?.entraines ?? []} annonce={t(textes.entraines)} />
      {definition.error !== null && <AlerteErreur erreur={definition.error} />}
      <div className="actions">
        <button type="button" className="principal" disabled={effet === undefined || definition.isPending}
          onClick={effet === undefined ? undefined : () => { definition.mutate(effet.inactifs, { onSuccess: onFermer }); }}>
          {t(textes.action)}
        </button>
        <button type="button" onClick={onFermer}>{t("commun.annuler")}</button>
      </div>
    </ModaleDialogue>
  );
}
