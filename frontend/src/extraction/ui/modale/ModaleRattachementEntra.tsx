import { useId, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useRattacherIdentiteEntra } from "../../application/cas-utilisation/useComptesOdbc";
import type { PointAccesOdbc } from "../../domaine/modele/CompteOdbc";
import { chaineConnexionEntra } from "../../domaine/regle/chaineConnexionOdbc";

interface Proprietes {
  readonly pointAcces: PointAccesOdbc;
  readonly onFermer: () => void;
}

/**
 * Rattachement d'une identité Entra ID comme compte ODBC (ST-77, ADR 0064) : l'analyste se connecte depuis Excel ou Power BI avec son
 * propre compte (authentification « Microsoft Entra ID »), sa MFA et l'accès conditionnel de l'organisme. Aucun secret n'est remis.
 */
export function ModaleRattachementEntra({ pointAcces, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const idChaine = useId();
  const rattachement = useRattacherIdentiteEntra();
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const formulaire = new FormData(evenement.currentTarget);
    rattachement.mutate({ identite: valeurDuChamp(formulaire, "identite").trim(), libelle: valeurDuChamp(formulaire, "libelle").trim() });
  };
  return (
    <ModaleDialogue titre={t("comptesOdbc.entra.titre")} onFermer={onFermer}>
      {rattachement.data === undefined ? (
        <>
          {rattachement.isError && <AlerteErreur erreur={rattachement.error} />}
          <p>{t("comptesOdbc.entra.explication")}</p>
          <form onSubmit={soumettre} noValidate>
            <ChampFormulaire libelle={t("comptesOdbc.champ.identite")} nom="identite" erreur={rattachement.error}
              aide={t("comptesOdbc.entra.aideIdentite")} />
            <ChampFormulaire libelle={t("comptesOdbc.champ.libelle")} nom="libelle" erreur={rattachement.error} />
            <button type="submit" disabled={rattachement.isPending}>{t("comptesOdbc.entra.rattacher")}</button>
          </form>
        </>
      ) : (
        <>
          <p role="status">{t("comptesOdbc.entra.rattache", { identite: rattachement.data.nom })}</p>
          <p>{t("comptesOdbc.entra.connexion")}</p>
          <label htmlFor={idChaine}>{t("comptesOdbc.remis.chaine")}</label>
          <textarea id={idChaine} readOnly rows={4} value={chaineConnexionEntra(pointAcces, rattachement.data)} />
          <p>{t("comptesOdbc.remis.schema", { schema: pointAcces.schema })}</p>
        </>
      )}
    </ModaleDialogue>
  );
}
