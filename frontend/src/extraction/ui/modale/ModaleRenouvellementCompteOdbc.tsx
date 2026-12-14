import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useRenouvelerCompteOdbc } from "../../application/cas-utilisation/useComptesOdbc";
import type { CompteOdbc, PointAccesOdbc } from "../../domaine/modele/CompteOdbc";
import { IdentifiantsOdbcRemis } from "../composant/IdentifiantsOdbcRemis";

interface Proprietes {
  readonly compte: CompteOdbc;
  readonly pointAcces: PointAccesOdbc;
  readonly onFermer: () => void;
}

/** Rotation du mot de passe (ST-74) : confirmation, puis nouveau mot de passe montré une fois ; l'ancien cesse aussitôt de valoir. */
export function ModaleRenouvellementCompteOdbc({ compte, pointAcces, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const renouvellement = useRenouvelerCompteOdbc(compte.nom);
  const fermer = () => {
    renouvellement.reset();
    onFermer();
  };
  return (
    <ModaleDialogue titre={t("comptesOdbc.renouvellement.titre")} onFermer={fermer}>
      {renouvellement.data === undefined ? (
        <>
          {renouvellement.isError && <AlerteErreur erreur={renouvellement.error} />}
          <p>{t("comptesOdbc.renouvellement.explication", { libelle: compte.libelle })}</p>
          <button type="button" disabled={renouvellement.isPending} onClick={() => { renouvellement.mutate(); }}>
            {t("comptesOdbc.renouvellement.confirmer")}
          </button>
        </>
      ) : (
        <IdentifiantsOdbcRemis emis={renouvellement.data} pointAcces={pointAcces} />
      )}
    </ModaleDialogue>
  );
}
