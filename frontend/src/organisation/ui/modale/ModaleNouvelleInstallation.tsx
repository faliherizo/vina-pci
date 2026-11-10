import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useCreerInstallation } from "../../application/cas-utilisation/useCreerInstallation";
import { normaliserCode } from "../../domaine/regle/normaliserCode";

interface Proprietes {
  readonly onFermer: () => void;
}

/** Création d'une installation (MT-03, CA-1, CA-2) ; la modale se ferme une fois l'installation enregistrée. */
export function ModaleNouvelleInstallation({ onFermer }: Proprietes) {
  const { t } = useTranslation();
  const creation = useCreerInstallation();
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    creation.mutate(
      { code: normaliserCode(valeurDuChamp(donnees, "code")), nom: valeurDuChamp(donnees, "nom"), activeDu: valeurDuChamp(donnees, "activeDu") },
      { onSuccess: onFermer },
    );
  };
  return (
    <ModaleDialogue titre={t("organisation.creation.titre")} onFermer={onFermer}>
      {creation.isError && <AlerteErreur erreur={creation.error} />}
      <form onSubmit={soumettre} noValidate>
        <ChampFormulaire libelle={t("organisation.champ.code")} aide={t("organisation.champ.aideCode")} nom="code" erreur={creation.error} />
        <ChampFormulaire libelle={t("organisation.champ.nom")} nom="nom" erreur={creation.error} />
        <ChampFormulaire libelle={t("organisation.creation.activeDu")} aide={t("organisation.creation.aideActiveDu")} nom="activeDu"
          type="date" erreur={creation.error} />
        <button type="submit" disabled={creation.isPending}>{t("organisation.creation.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}
