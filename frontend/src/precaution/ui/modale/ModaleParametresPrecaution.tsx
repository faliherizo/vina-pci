import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useDesignerPrecaution } from "../../application/cas-utilisation/useCommandesPrecaution";
import type { ParametresPrecaution } from "../../domaine/modele/Precaution";

interface Proprietes {
  readonly parametres: ParametresPrecaution;
  readonly onFermer: () => void;
}

const CHAMPS = [["catalogueTypesId", "types"], ["catalogueMotifsId", "motifs"], ["catalogueMotifsLeveeId", "motifsLevee"]] as const;

/** Le tenant désigne ses catalogues de types, de motifs et de motifs de levée (ST-04, CA-7) : aucun nom n'est figé. */
export function ModaleParametresPrecaution({ parametres, onFermer }: Proprietes) {
  const { t, i18n } = useTranslation();
  const designation = useDesignerPrecaution();
  const options = parametres.catalogues.map((catalogue) => ({
    valeur: catalogue.id, libelle: `${catalogue.code} — ${libelleTraduit(catalogue.libelles, i18n.language, catalogue.code)}`,
  }));
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    const catalogue = (nom: string) => valeurDuChamp(donnees, nom) || null;
    designation.mutate({ catalogueTypesId: catalogue("catalogueTypesId"), catalogueMotifsId: catalogue("catalogueMotifsId"),
      catalogueMotifsLeveeId: catalogue("catalogueMotifsLeveeId") }, { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("precaution.parametres.modification")} onFermer={onFermer}>
      <p>{t("precaution.parametres.explication")}</p>
      {designation.isError && <AlerteErreur erreur={designation.error} />}
      <form onSubmit={soumettre} noValidate>
        {CHAMPS.map(([nom, role]) => (
          <ChampSelection key={nom} libelle={t(`precaution.parametres.catalogue.${role}`)} nom={nom} options={options}
            optionVide={t("precaution.aucun")} valeurInitiale={parametres[nom] ?? ""} erreur={designation.error} />
        ))}
        <button type="submit" disabled={designation.isPending}>{t("precaution.parametres.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}
