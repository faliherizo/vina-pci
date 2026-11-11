import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useDeclarerPrecaution } from "../../application/cas-utilisation/useCommandesPrecaution";
import type { InstallationGeree, ParametresPrecaution, ValeurPrecaution } from "../../domaine/modele/Precaution";
import { libelleValeur } from "../../domaine/regle/libelleValeur";
import { ChampMoment } from "../composant/ChampMoment";

interface Proprietes {
  readonly patient: string;
  readonly parametres: ParametresPrecaution;
  readonly installations: readonly InstallationGeree[];
  readonly onFermer: () => void;
}

/** Déclaration d'une précaution (ST-04, UI-36) : seules les valeurs en vigueur des catalogues désignés sont proposées. */
export function ModaleDeclarationPrecaution({ patient, parametres, installations, onFermer }: Proprietes) {
  const { t, i18n } = useTranslation();
  const declaration = useDeclarerPrecaution(patient);
  const options = (valeurs: readonly ValeurPrecaution[]) => valeurs.filter((valeur) => valeur.estEnVigueur)
    .map((valeur) => ({ valeur: valeur.id, libelle: libelleValeur(valeurs, valeur.id, i18n.language) }));
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    const champ = (nom: string) => valeurDuChamp(donnees, nom);
    declaration.mutate({ installationId: champ("installationId"), typeId: champ("typeId"), motifId: champ("motifId"),
      debut: champ("debut") }, { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("precaution.declaration.titre")} onFermer={onFermer}>
      {declaration.isError && <AlerteErreur erreur={declaration.error} />}
      <form onSubmit={soumettre} noValidate>
        <ChampSelection libelle={t("precaution.champ.installation")} nom="installationId" optionVide={t("precaution.choisir")}
          options={installations.map((installation) => ({ valeur: installation.id, libelle: `${installation.code} — ${installation.nom}` }))}
          erreur={declaration.error} />
        <ChampSelection libelle={t("precaution.champ.type")} nom="typeId" optionVide={t("precaution.choisir")}
          options={options(parametres.types)} erreur={declaration.error} />
        <ChampSelection libelle={t("precaution.champ.motif")} nom="motifId" optionVide={t("precaution.choisir")}
          options={options(parametres.motifs)} erreur={declaration.error} />
        <ChampMoment libelle={t("precaution.champ.debut")} nom="debut" erreur={declaration.error} />
        <button type="submit" disabled={declaration.isPending}>{t("precaution.declaration.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}
