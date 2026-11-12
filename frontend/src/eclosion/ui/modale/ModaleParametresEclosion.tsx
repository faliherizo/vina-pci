import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useDesignerEclosion } from "../../application/cas-utilisation/useCommandesEclosion";
import type { ParametresEclosion } from "../../domaine/modele/Eclosion";

export const ROLES_CATALOGUES = [["catalogueCategoriesId", "categories"], ["catalogueAgentsId", "agents"],
  ["catalogueMesuresId", "mesures"], ["catalogueProgrammesId", "programmes"]] as const;

interface Proprietes {
  readonly parametres: ParametresEclosion;
  readonly onFermer: () => void;
}

/** Le tenant désigne ses catalogues (ADR 0005) ; changer le catalogue des programmes efface les règles de signal. */
export function ModaleParametresEclosion({ parametres, onFermer }: Proprietes) {
  const { t, i18n } = useTranslation();
  const designation = useDesignerEclosion();
  const options = parametres.catalogues.map((catalogue) => ({
    valeur: catalogue.id, libelle: `${catalogue.code} — ${libelleTraduit(catalogue.libelles, i18n.language, catalogue.code)}`,
  }));
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    const choix = (nom: string) => valeurDuChamp(donnees, nom) || null;
    designation.mutate({ catalogueCategoriesId: choix("catalogueCategoriesId"), catalogueAgentsId: choix("catalogueAgentsId"),
      catalogueMesuresId: choix("catalogueMesuresId"), catalogueProgrammesId: choix("catalogueProgrammesId") }, { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("eclosion.parametres.modification")} onFermer={onFermer}>
      {designation.isError && <AlerteErreur erreur={designation.error} />}
      <form onSubmit={soumettre} noValidate>
        {ROLES_CATALOGUES.map(([nom, role]) => (
          <ChampSelection key={nom} libelle={t(`eclosion.parametres.catalogue.${role}`)} nom={nom} options={options}
            optionVide={t("eclosion.aucun")} valeurInitiale={parametres[nom] ?? ""} erreur={designation.error} />
        ))}
        <button type="submit" disabled={designation.isPending}>{t("eclosion.parametres.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}
