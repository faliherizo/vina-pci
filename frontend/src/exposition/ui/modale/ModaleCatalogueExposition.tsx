import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useDesignerTypes } from "../../application/cas-utilisation/useCommandesExposition";
import type { ParametresExposition } from "../../domaine/modele/Exposition";

/** Le tenant désigne son catalogue des types d'exposition (ADR 0005) ; en changer efface les modes de dénombrement. */
export function ModaleCatalogueExposition({ parametres, onFermer }: { readonly parametres: ParametresExposition; readonly onFermer: () => void }) {
  const { t, i18n } = useTranslation();
  const designation = useDesignerTypes();
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    designation.mutate(valeurDuChamp(new FormData(evenement.currentTarget), "catalogueTypesId") || null, { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("exposition.parametres.catalogue")} onFermer={onFermer}>
      <p>{t("exposition.parametres.avertissement")}</p>
      {designation.isError && <AlerteErreur erreur={designation.error} />}
      <form onSubmit={soumettre} noValidate>
        <ChampSelection libelle={t("exposition.parametres.catalogue")} nom="catalogueTypesId" optionVide={t("exposition.aucun")}
          options={parametres.catalogues.map((catalogue) => ({ valeur: catalogue.id,
            libelle: `${catalogue.code} — ${libelleTraduit(catalogue.libelles, i18n.language, catalogue.code)}` }))}
          valeurInitiale={parametres.catalogueTypesId ?? ""} erreur={designation.error} />
        <button type="submit" disabled={designation.isPending}>{t("exposition.parametres.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}
