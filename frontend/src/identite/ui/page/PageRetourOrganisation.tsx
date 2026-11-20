import { useTranslation } from "react-i18next";
import { Link, Navigate, useSearchParams } from "react-router";
import { useRetourOrganisation } from "../../application/cas-utilisation/useConnexionOrganisation";
import { retourApresConnexion } from "../../../commun/domaine/regle/cheminConnexion";

/**
 * Retour du fournisseur d'identité (ST-14) : le code reçu est échangé une seule fois (état PKCE vérifié), la session de l'onglet
 * s'ouvre, puis la page demandée avant la connexion s'affiche ; un refus renvoie à la connexion.
 */
export function PageRetourOrganisation() {
  const { t } = useTranslation();
  const [parametres] = useSearchParams();
  const echange = useRetourOrganisation(parametres.get("code") ?? "", parametres.get("state") ?? "");
  if (echange.isSuccess) return <Navigate to={retourApresConnexion(echange.data)} replace />;
  return (
    <main className="connexion">
      <h1>{t("connexion.titre")}</h1>
      {echange.isPending && <p role="status">{t("connexion.organisation.retour")}</p>}
      {echange.isError && (
        <>
          <p role="alert">{t("connexion.organisation.refus")}</p>
          <Link to="/connexion">{t("connexion.organisation.reessayer")}</Link>
        </>
      )}
    </main>
  );
}
