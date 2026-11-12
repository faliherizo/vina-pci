import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useAjusterEclosion } from "../../application/cas-utilisation/useCommandesEclosion";
import type { DetailEclosion, InstallationEclosion, ParametresEclosion } from "../../domaine/modele/Eclosion";
import { CasesACocher } from "../composant/CasesACocher";
import { optionsInstallations, optionsValeurs } from "../../domaine/regle/optionsEclosion";

interface Proprietes {
  readonly detail: DetailEclosion;
  readonly parametres: ParametresEclosion;
  readonly installations: readonly InstallationEclosion[];
  readonly onFermer: () => void;
}

/** Lieux et mesures d'une éclosion ouverte (règle 5) : cases pré-cochées selon l'état enregistré. */
export function ModalePerimetre({ detail, parametres, installations, onFermer }: Proprietes) {
  const { t, i18n } = useTranslation();
  const ajustement = useAjusterEclosion(detail.eclosion.id);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    ajustement.mutate({ lieux: donnees.getAll("lieux").map(String), mesures: donnees.getAll("mesures").map(String) },
      { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("eclosion.perimetre.titre")} onFermer={onFermer}>
      {ajustement.isError && <AlerteErreur erreur={ajustement.error} />}
      <form onSubmit={soumettre} noValidate>
        <CasesACocher legende={t("eclosion.colonne.lieux")} nom="lieux" options={optionsInstallations(installations)}
          cochees={detail.eclosion.lieux} erreur={ajustement.error} vide={t("eclosion.aucuneInstallation")} />
        <CasesACocher legende={t("eclosion.mesures")} nom="mesures" options={optionsValeurs(parametres.mesures, i18n.language)}
          cochees={detail.mesures} erreur={ajustement.error} vide={t("eclosion.aucuneValeur")} />
        <button type="submit" disabled={ajustement.isPending}>{t("eclosion.perimetre.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}
