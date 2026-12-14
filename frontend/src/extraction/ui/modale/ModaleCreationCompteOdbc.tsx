import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useCreerCompteOdbc } from "../../application/cas-utilisation/useComptesOdbc";
import type { PointAccesOdbc } from "../../domaine/modele/CompteOdbc";
import { IdentifiantsOdbcRemis } from "../composant/IdentifiantsOdbcRemis";

interface Proprietes {
  readonly pointAcces: PointAccesOdbc;
  readonly onFermer: () => void;
}

/** Création d'un compte ODBC (ST-74) : libellé, puis identifiants montrés une seule fois ; fermer les efface de l'écran et de la mémoire. */
export function ModaleCreationCompteOdbc({ pointAcces, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const creation = useCreerCompteOdbc();
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    creation.mutate(valeurDuChamp(new FormData(evenement.currentTarget), "libelle").trim());
  };
  const fermer = () => {
    creation.reset();
    onFermer();
  };
  return (
    <ModaleDialogue titre={t("comptesOdbc.creation.titre")} onFermer={fermer}>
      {creation.data === undefined ? (
        <>
          {creation.isError && <AlerteErreur erreur={creation.error} />}
          <p>{t("comptesOdbc.creation.explication")}</p>
          <form onSubmit={soumettre} noValidate>
            <ChampFormulaire libelle={t("comptesOdbc.champ.libelle")} nom="libelle" erreur={creation.error} />
            <button type="submit" disabled={creation.isPending}>{t("comptesOdbc.creation.creer")}</button>
          </form>
        </>
      ) : (
        <IdentifiantsOdbcRemis emis={creation.data} pointAcces={pointAcces} />
      )}
    </ModaleDialogue>
  );
}
