import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { usePublier } from "../../application/cas-utilisation/useCommandesSurveillance";
import type { Definition } from "../../domaine/modele/Surveillance";

interface Proprietes {
  readonly definition: Definition;
  readonly onFermer: () => void;
}

/** Approbation et publication du brouillon (ST-03, règle 2) : par une autre personne que son auteur, à une date d'effet. */
export function ModalePublication({ definition, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const publication = usePublier(definition.id);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    publication.mutate(valeurDuChamp(new FormData(evenement.currentTarget), "effetDu"), { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("surveillance.publication.titre", { code: definition.code })} onFermer={onFermer}>
      <p>{t("surveillance.publication.explication")}</p>
      {publication.isError && <AlerteErreur erreur={publication.error} />}
      <form onSubmit={soumettre} noValidate>
        <ChampFormulaire libelle={t("surveillance.publication.effetDu")} aide={t("surveillance.publication.aideEffet")} nom="effetDu"
          type="date" erreur={publication.error} />
        <button type="submit" disabled={publication.isPending}>{t("surveillance.publication.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}
