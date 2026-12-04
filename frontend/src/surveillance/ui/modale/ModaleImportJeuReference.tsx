import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useImporterJeuReference } from "../../application/cas-utilisation/useCommandesSurveillance";
import { nombreImportables, type JeuReference } from "../../domaine/modele/Surveillance";

/** Confirmation de l'import du jeu de référence (ST-31, R-4) : les brouillons de l'éditeur restent à approuver. */
export function ModaleImportJeuReference({ jeu, onFermer }: { readonly jeu: JeuReference; readonly onFermer: () => void }) {
  const { t } = useTranslation();
  const importation = useImporterJeuReference();
  const importables = nombreImportables(jeu);
  return (
    <ModaleDialogue titre={t("surveillance.jeuReference.confirmation.titre")} onFermer={onFermer}>
      <p>{t("surveillance.jeuReference.confirmation.explication", { count: importables, revision: jeu.revision })}</p>
      {importation.isError && <AlerteErreur erreur={importation.error} />}
      <button type="button" disabled={importation.isPending} onClick={() => importation.mutate(undefined, { onSuccess: onFermer })}>
        {t("surveillance.jeuReference.confirmation.importer")}
      </button>
    </ModaleDialogue>
  );
}
