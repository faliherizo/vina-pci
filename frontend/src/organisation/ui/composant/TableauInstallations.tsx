import { useTranslation } from "react-i18next";
import { peutEtreFermee, type Installation } from "../../domaine/modele/Installation";

interface Proprietes {
  readonly installations: readonly Installation[];
  readonly onUnites: (installation: Installation) => void;
  readonly onFermer: (installation: Installation) => void;
}

/** Installations du tenant ; chaque action nomme l'installation visée (noms accessibles distincts). */
export function TableauInstallations({ installations, onUnites, onFermer }: Proprietes) {
  const { t } = useTranslation();
  return (
    <table>
      <thead>
        <tr>
          <th scope="col">{t("organisation.colonne.installation")}</th>
          <th scope="col">{t("organisation.colonne.periode")}</th>
          <th scope="col">{t("organisation.colonne.etat")}</th>
          <th scope="col">{t("organisation.colonne.actions")}</th>
        </tr>
      </thead>
      <tbody>
        {installations.map((installation) => (
          <tr key={installation.id}>
            <td>{`${installation.code} — ${installation.nom}`}</td>
            <td>
              {installation.activeAu === null
                ? t("organisation.periode.depuis", { debut: installation.activeDu })
                : t("organisation.periode.bornee", { debut: installation.activeDu, fin: installation.activeAu })}
            </td>
            <td>{t(installation.estActive ? "organisation.etat.active" : "organisation.etat.inactive")}</td>
            <td>
              <div className="actions">
                <button type="button" onClick={() => onUnites(installation)}>
                  {t("organisation.action.unites", { code: installation.code })}
                </button>
                {peutEtreFermee(installation) && (
                  <button type="button" onClick={() => onFermer(installation)}>
                    {t("organisation.action.fermer", { code: installation.code })}
                  </button>
                )}
              </div>
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}
