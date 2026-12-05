import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useDesignerChirurgiens } from "../../application/cas-utilisation/useCommandesExposition";
import type { ParametresExposition } from "../../domaine/modele/Exposition";

/** Le tenant désigne, dans son référentiel, le catalogue de ses chirurgiens (ST-37, ADR 0046) ; « Aucun » retire la désignation. */
export function ModaleCatalogueChirurgiens({ parametres, onFermer }: { readonly parametres: ParametresExposition; readonly onFermer: () => void }) {
  const { t, i18n } = useTranslation();
  const designation = useDesignerChirurgiens();
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    designation.mutate(valeurDuChamp(new FormData(evenement.currentTarget), "catalogueChirurgiensId") || null, { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("exposition.parametres.catalogueChirurgiens")} onFermer={onFermer}>
      <p>{t("exposition.parametres.explicationChirurgiens")}</p>
      {designation.isError && <AlerteErreur erreur={designation.error} />}
      <form onSubmit={soumettre} noValidate>
        <ChampSelection libelle={t("exposition.parametres.catalogueChirurgiens")} nom="catalogueChirurgiensId" optionVide={t("exposition.aucun")}
          options={parametres.catalogues.map((catalogue) => ({ valeur: catalogue.id,
            libelle: `${catalogue.code} — ${libelleTraduit(catalogue.libelles, i18n.language, catalogue.code)}` }))}
          valeurInitiale={parametres.catalogueChirurgiensId ?? ""} erreur={designation.error} />
        <button type="submit" disabled={designation.isPending}>{t("exposition.parametres.enregistrerChirurgiens")}</button>
      </form>
    </ModaleDialogue>
  );
}
