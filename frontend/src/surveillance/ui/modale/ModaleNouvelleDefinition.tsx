import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useCreerDefinition } from "../../application/cas-utilisation/useCommandesSurveillance";
import type { ParametresSurveillance } from "../../domaine/modele/Surveillance";

interface Proprietes {
  readonly parametres: ParametresSurveillance;
  readonly onFermer: () => void;
}

/** Nouvelle définition (ST-03, règle 5) : code, libellé et programme en vigueur du catalogue désigné par le tenant. */
export function ModaleNouvelleDefinition({ parametres, onFermer }: Proprietes) {
  const { t, i18n } = useTranslation();
  const creation = useCreerDefinition();
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    creation.mutate({ code: valeurDuChamp(donnees, "code"), libelle: valeurDuChamp(donnees, "libelles"),
      programmeId: valeurDuChamp(donnees, "programmeId") }, { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("surveillance.definitions.creation.titre")} onFermer={onFermer}>
      {creation.isError && <AlerteErreur erreur={creation.error} />}
      <form onSubmit={soumettre} noValidate>
        <ChampFormulaire libelle={t("surveillance.champ.code")} aide={t("surveillance.definitions.creation.aideCode")} nom="code"
          erreur={creation.error} />
        <ChampFormulaire libelle={t("surveillance.champ.libelle")} nom="libelles" erreur={creation.error} />
        <ChampSelection libelle={t("surveillance.champ.programme")} nom="programmeId" optionVide={t("surveillance.choisir")}
          options={parametres.programmes.filter((programme) => programme.estEnVigueur).map((programme) => ({
            valeur: programme.id, libelle: `${programme.code} — ${libelleTraduit(programme.libelles, i18n.language, programme.code)}`,
          }))}
          erreur={creation.error} />
        <button type="submit" disabled={creation.isPending}>{t("surveillance.definitions.creation.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}
