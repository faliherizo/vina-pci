import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useDeclarerExposition } from "../../application/cas-utilisation/useCommandesExposition";
import type { InstallationExposition, ParametresExposition } from "../../domaine/modele/Exposition";
import { chirurgiensProposes } from "../../domaine/regle/libelleChirurgien";
import { libelleValeur } from "../../domaine/regle/libelleValeur";

interface Proprietes {
  readonly patient: string;
  readonly parametres: ParametresExposition;
  readonly installations: readonly InstallationExposition[];
  readonly onFermer: () => void;
}

/** Précisions facultatives d'une intervention : chirurgien choisi dans le catalogue désigné (ST-37), type de chirurgie (ST-21). */
function ChampsIntervention({ parametres, erreur }: { readonly parametres: ParametresExposition; readonly erreur: unknown }) {
  const { t } = useTranslation();
  return (
    <fieldset>
      <legend>{t("exposition.intervention.titre")}</legend>
      {parametres.catalogueChirurgiensId === null
        ? <p>{t("exposition.intervention.aucunCatalogue")}</p>
        : <ChampSelection libelle={t("exposition.intervention.chirurgien")} nom="chirurgienId" optionVide={t("exposition.aucun")}
          options={chirurgiensProposes(parametres.chirurgiens)} erreur={erreur} />}
      <ChampFormulaire libelle={t("exposition.intervention.typeChirurgie")} nom="typeChirurgie" erreur={erreur} />
    </fieldset>
  );
}

/**
 * Déclaration d'une exposition (ST-03 bis, règle 1) : types en vigueur du catalogue désigné, installations de la portée ; précisions
 * facultatives d'une intervention (ST-21, ST-37).
 */
export function ModaleDeclarationExposition({ patient, parametres, installations, onFermer }: Proprietes) {
  const { t, i18n } = useTranslation();
  const declaration = useDeclarerExposition(patient);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    const champ = (nom: string) => valeurDuChamp(donnees, nom);
    declaration.mutate({ typeId: champ("typeId"), installationId: champ("installationId"), debut: champ("debut"),
      chirurgienId: champ("chirurgienId"), typeChirurgie: champ("typeChirurgie") }, { onSuccess: onFermer });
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
        <ChampsIntervention parametres={parametres} erreur={declaration.error} />
        <button type="submit" disabled={declaration.isPending}>{t("exposition.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}
