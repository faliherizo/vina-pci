import { useTranslation } from "react-i18next";
import { Link } from "react-router";
import type { LocataireDuModule } from "../../domaine/modele/Locataire";

interface Proprietes {
  readonly libelleModule: string;
  readonly locataires: readonly LocataireDuModule[];
  readonly estSocle: boolean;
  readonly onBasculer: (locataire: LocataireDuModule) => void;
}

/**
 * Tenants d'un module (ST-65, CA-5) : statut du tenant, état du module, bascule par tenant (jamais pour un module du socle). Comme sur la
 * fiche du tenant, le serveur refuse la bascule sans la permission d'administrer ; la modale affiche ce refus.
 */
export function TableauLocatairesModule({ libelleModule, locataires, estSocle, onBasculer }: Proprietes) {
  const { t } = useTranslation();
  return (
    <table>
      <caption>{t("plateforme.catalogue.tableau", { module: libelleModule })}</caption>
      <thead>
        <tr>
          <th scope="col">{t("plateforme.champs.code")}</th>
          <th scope="col">{t("plateforme.champs.nom")}</th>
          <th scope="col">{t("plateforme.champs.statut")}</th>
          <th scope="col">{t("plateforme.modules.etat")}</th>
          {!estSocle && <th scope="col">{t("plateforme.catalogue.action")}</th>}
        </tr>
      </thead>
      <tbody>
        {locataires.map((locataire) => (
          <tr key={locataire.id}>
            <th scope="row"><Link to={`/plateforme/locataires/${locataire.id}`}>{locataire.code}</Link></th>
            <td>{locataire.nom}</td>
            <td>{t(`plateforme.statuts.${locataire.statut}`)}</td>
            <td>{t(estSocle ? "plateforme.modules.socle" : locataire.estModuleActif ? "plateforme.modules.actif" : "plateforme.modules.inactif")}</td>
            {!estSocle && (
              <td>
                <button type="button" onClick={() => { onBasculer(locataire); }}>
                  {t(locataire.estModuleActif ? "plateforme.catalogue.desactiver" : "plateforme.catalogue.activer",
                    { tenant: locataire.code })}
                </button>
              </td>
            )}
          </tr>
        ))}
      </tbody>
    </table>
  );
}
