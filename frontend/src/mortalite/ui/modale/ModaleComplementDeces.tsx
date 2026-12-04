import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useCompleterDeces } from "../../application/cas-utilisation/useMortalite";
import { IMPUTABILITES, type Deces } from "../../domaine/modele/Mortalite";
import { ChampCause } from "../composant/ChampCause";

interface Proprietes {
  readonly patient: string;
  readonly deces: Deces;
  readonly onFermer: () => void;
}

/** Complément d'un décès (ST-34, R-8) : cause et imputabilité, préremplies ; la date, reçue de l'ADT ou saisie, ne change pas. */
export function ModaleComplementDeces({ patient, deces, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const complement = useCompleterDeces(patient, deces.id);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    complement.mutate({ cause: valeurDuChamp(donnees, "cause").trim(), imputabilite: valeurDuChamp(donnees, "imputabilite") },
      { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("mortalite.complement.titre")} onFermer={onFermer}>
      {complement.isError && <AlerteErreur erreur={complement.error} />}
      <p>{t("mortalite.complement.explication", { date: deces.date })}</p>
      <form onSubmit={soumettre} noValidate>
        <ChampCause erreur={complement.error} valeurInitiale={deces.cause ?? ""} />
        <ChampSelection libelle={t("mortalite.champ.imputabilite")} nom="imputabilite" valeurInitiale={deces.imputabilite}
          options={IMPUTABILITES.map((code) => ({ valeur: code, libelle: t(`mortalite.imputabilite.${code}`) }))} erreur={complement.error} />
        <button type="submit" disabled={complement.isPending}>{t("mortalite.complement.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}
