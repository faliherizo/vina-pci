import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useDesignerProgrammes } from "../../application/cas-utilisation/useCommandesSurveillance";
import type { ParametresSurveillance } from "../../domaine/modele/Surveillance";

interface Proprietes {
  readonly parametres: ParametresSurveillance;
  readonly onFermer: () => void;
}

/** Le tenant désigne lequel de ses catalogues fournit ses programmes de surveillance : aucun nom n'est figé. */
export function ModaleParametresSurveillance({ parametres, onFermer }: Proprietes) {
  const { t, i18n } = useTranslation();
  const designation = useDesignerProgrammes();
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    designation.mutate(valeurDuChamp(new FormData(evenement.currentTarget), "catalogueProgrammesId") || null, { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("surveillance.parametres.titre")} onFermer={onFermer}>
      {designation.isError && <AlerteErreur erreur={designation.error} />}
      <form onSubmit={soumettre} noValidate>
        <ChampSelection libelle={t("surveillance.parametres.catalogue")} nom="catalogueProgrammesId" optionVide={t("surveillance.aucun")}
          options={parametres.catalogues.map((catalogue) => ({
            valeur: catalogue.id, libelle: `${catalogue.code} — ${libelleTraduit(catalogue.libelles, i18n.language, catalogue.code)}`,
          }))}
          valeurInitiale={parametres.catalogueProgrammesId ?? ""} erreur={designation.error} />
        <button type="submit" disabled={designation.isPending}>{t("surveillance.parametres.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}
