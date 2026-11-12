import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useCreerIndicateur } from "../../application/cas-utilisation/useCommandesAnalytique";
import type { ParametresAnalytique } from "../../domaine/modele/Analytique";
import { ChampsFormule, saisieFormule } from "../composant/ChampsFormule";

interface Proprietes {
  readonly parametres: ParametresAnalytique;
  readonly onFermer: () => void;
}

/** Création d'un indicateur (ST-08, règle 5) : code unique du tenant, libellés, formule ; version 1. */
export function ModaleIndicateur({ parametres, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const creation = useCreerIndicateur();
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    creation.mutate({ code: valeurDuChamp(donnees, "code"), libelleFr: valeurDuChamp(donnees, "libelles"),
      libelleEn: valeurDuChamp(donnees, "libelleEn"), formule: saisieFormule(donnees) }, { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("analytique.indicateurs.nouveau")} onFermer={onFermer}>
      {creation.isError && <AlerteErreur erreur={creation.error} />}
      <form onSubmit={soumettre} noValidate>
        <ChampFormulaire libelle={t("analytique.indicateurs.code")} nom="code" erreur={creation.error} aide={t("analytique.indicateurs.codeAide")} />
        <ChampFormulaire libelle={t("analytique.indicateurs.libelleFr")} nom="libelles" erreur={creation.error} />
        <ChampFormulaire libelle={t("analytique.indicateurs.libelleEn")} nom="libelleEn" erreur={creation.error} />
        <ChampsFormule parametres={parametres} erreur={creation.error} />
        <button type="submit" disabled={creation.isPending}>{t("analytique.indicateurs.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}
