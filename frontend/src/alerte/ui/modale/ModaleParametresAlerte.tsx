import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useDesignerAlerte } from "../../application/cas-utilisation/useCommandesAlerte";
import type { ParametresAlerte } from "../../domaine/modele/Alerte";

interface Proprietes {
  readonly parametres: ParametresAlerte;
  readonly onFermer: () => void;
}

const CHAMPS = [["catalogueAgentsId", "agents"], ["catalogueMotifsFinId", "motifsFin"]] as const;

/** Le tenant désigne ses catalogues des agents et des motifs de fin de portage (ST-05) : aucun agent n'est figé. */
export function ModaleParametresAlerte({ parametres, onFermer }: Proprietes) {
  const { t, i18n } = useTranslation();
  const designation = useDesignerAlerte();
  const options = parametres.catalogues.map((catalogue) => ({
    valeur: catalogue.id, libelle: `${catalogue.code} — ${libelleTraduit(catalogue.libelles, i18n.language, catalogue.code)}`,
  }));
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    designation.mutate({ catalogueAgentsId: valeurDuChamp(donnees, "catalogueAgentsId") || null,
      catalogueMotifsFinId: valeurDuChamp(donnees, "catalogueMotifsFinId") || null }, { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("alerte.parametres.modification")} onFermer={onFermer}>
      {designation.isError && <AlerteErreur erreur={designation.error} />}
      <form onSubmit={soumettre} noValidate>
        {CHAMPS.map(([nom, role]) => (
          <ChampSelection key={nom} libelle={t(`alerte.parametres.catalogue.${role}`)} nom={nom} options={options}
            optionVide={t("alerte.aucun")} valeurInitiale={parametres[nom] ?? ""} erreur={designation.error} />
        ))}
        <button type="submit" disabled={designation.isPending}>{t("alerte.parametres.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}
