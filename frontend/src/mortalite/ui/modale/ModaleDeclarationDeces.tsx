import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useDeclarerDeces } from "../../application/cas-utilisation/useMortalite";
import { IMPUTABILITE_PAR_DEFAUT, IMPUTABILITES, type InstallationMortalite } from "../../domaine/modele/Mortalite";
import { libelleInstallation } from "../../domaine/regle/libelleMortalite";
import { ChampCause } from "../composant/ChampCause";

interface Proprietes {
  readonly patient: string;
  readonly installations: readonly InstallationMortalite[];
  readonly onFermer: () => void;
}

/** Déclaration du décès (ST-22, règle 1) : installation de la portée, date non future, cause bornée, imputabilité (« indéterminée »). */
export function ModaleDeclarationDeces({ patient, installations, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const declaration = useDeclarerDeces(patient);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    declaration.mutate({ installationId: valeurDuChamp(donnees, "installationId"), date: valeurDuChamp(donnees, "date"),
      cause: valeurDuChamp(donnees, "cause").trim(), imputabilite: valeurDuChamp(donnees, "imputabilite") }, { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("mortalite.titreDeclaration")} onFermer={onFermer}>
      {declaration.isError && <AlerteErreur erreur={declaration.error} />}
      <form onSubmit={soumettre} noValidate>
        <ChampSelection libelle={t("mortalite.champ.installation")} nom="installationId" optionVide={t("mortalite.choisir")}
          options={installations.map((installation) => ({ valeur: installation.id, libelle: libelleInstallation(installations, installation.id) }))}
          erreur={declaration.error} />
        <ChampFormulaire libelle={t("mortalite.champ.date")} nom="date" type="date" erreur={declaration.error} />
        <ChampCause erreur={declaration.error} />
        <ChampSelection libelle={t("mortalite.champ.imputabilite")} nom="imputabilite" valeurInitiale={IMPUTABILITE_PAR_DEFAUT}
          options={IMPUTABILITES.map((code) => ({ valeur: code, libelle: t(`mortalite.imputabilite.${code}`) }))} erreur={declaration.error} />
        <button type="submit" disabled={declaration.isPending}>{t("mortalite.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}
