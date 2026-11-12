import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useDeclarerExposition } from "../../application/cas-utilisation/useCommandesExposition";
import type { InstallationExposition, ParametresExposition } from "../../domaine/modele/Exposition";
import { libelleValeur } from "../../domaine/regle/libelleValeur";

interface Proprietes {
  readonly patient: string;
  readonly parametres: ParametresExposition;
  readonly installations: readonly InstallationExposition[];
  readonly onFermer: () => void;
}

/** Déclaration d'une exposition (ST-03 bis, règle 1) : types en vigueur du catalogue désigné, installations de la portée. */
export function ModaleDeclarationExposition({ patient, parametres, installations, onFermer }: Proprietes) {
  const { t, i18n } = useTranslation();
  const declaration = useDeclarerExposition(patient);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    declaration.mutate({ typeId: valeurDuChamp(donnees, "typeId"), installationId: valeurDuChamp(donnees, "installationId"),
      debut: valeurDuChamp(donnees, "debut") }, { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("exposition.declaration")} onFermer={onFermer}>
      {declaration.isError && <AlerteErreur erreur={declaration.error} />}
      <form onSubmit={soumettre} noValidate>
        <ChampSelection libelle={t("exposition.colonne.type")} nom="typeId" optionVide={t("exposition.choisir")}
          options={parametres.types.filter((type) => type.estEnVigueur)
            .map((type) => ({ valeur: type.id, libelle: libelleValeur(parametres.types, type.id, i18n.language) }))}
          erreur={declaration.error} />
        <ChampSelection libelle={t("exposition.colonne.installation")} nom="installationId" optionVide={t("exposition.choisir")}
          options={installations.map((installation) => ({ valeur: installation.id, libelle: `${installation.code} — ${installation.nom}` }))}
          erreur={declaration.error} />
        <ChampFormulaire libelle={t("exposition.debut")} nom="debut" type="datetime-local" erreur={declaration.error} />
        <button type="submit" disabled={declaration.isPending}>{t("exposition.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}
