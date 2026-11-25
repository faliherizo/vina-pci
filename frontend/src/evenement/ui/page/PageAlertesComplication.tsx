import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useAlertesComplication } from "../../application/cas-utilisation/useEvenements";
import { FormulairesAlerte } from "../composant/FormulairesAlerte";

/** Alertes de complication (ST-23, UI-72) : formulaires dont la saisie prévient les destinataires désignés par le tenant. */
export function PageAlertesComplication() {
  const { t } = useTranslation();
  const alertes = useAlertesComplication();
  return (
    <main>
      <h1>{t("evenement.alertes.titre")}</h1>
      <p>{t("evenement.alertes.explication")}</p>
      {alertes.isPending && <p role="status">{t("commun.chargement")}</p>}
      {alertes.isError && <AlerteErreur erreur={alertes.error} />}
      {alertes.data?.length === 0 && <p>{t("evenement.alertes.aucun")}</p>}
      {alertes.data !== undefined && alertes.data.length > 0 && <FormulairesAlerte formulaires={alertes.data} />}
    </main>
  );
}
