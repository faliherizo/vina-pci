import { useTranslation } from "react-i18next";
import { Link } from "react-router";
import type { Eclosion, InstallationEclosion, ParametresEclosion } from "../../domaine/modele/Eclosion";
import { libelleValeur } from "../../domaine/regle/libelleValeur";
import { codeInstallation } from "../../domaine/regle/optionsEclosion";

interface Proprietes {
  readonly eclosions: readonly Eclosion[];
  readonly parametres: ParametresEclosion;
  readonly installations: readonly InstallationEclosion[];
}

/** Registre des éclosions d'une page (ST-06, UI-40) : le numéro mène à la fiche. */
export function TableauEclosions({ eclosions, parametres, installations }: Proprietes) {
  const { t, i18n } = useTranslation();
  return (
    <table>
      <caption>{t("eclosion.registre")}</caption>
      <thead>
        <tr>
          <th scope="col">{t("eclosion.colonne.numero")}</th>
          <th scope="col">{t("eclosion.colonne.categorie")}</th>
          <th scope="col">{t("eclosion.colonne.agent")}</th>
          <th scope="col">{t("eclosion.colonne.lieux")}</th>
          <th scope="col">{t("eclosion.colonne.periode")}</th>
          <th scope="col">{t("eclosion.colonne.cas")}</th>
        </tr>
      </thead>
      <tbody>
        {eclosions.map((eclosion) => (
          <tr key={eclosion.id}>
            <td><Link to={`/eclosions/${encodeURIComponent(eclosion.id)}`}>{eclosion.numero}</Link></td>
            <td>{libelleValeur(parametres.categories, eclosion.categorieId, i18n.language)}</td>
            <td>{eclosion.agentId === null ? t("eclosion.agentInconnu") : libelleValeur(parametres.agents, eclosion.agentId, i18n.language)}</td>
            <td>{eclosion.lieux.map((lieu) => codeInstallation(installations, lieu)).join(", ")}</td>
            <td>{eclosion.fin === null ? t("eclosion.ouverteDepuis", { debut: eclosion.debut })
              : t("eclosion.periode", { debut: eclosion.debut, fin: eclosion.fin })}</td>
            <td>{eclosion.nombreCas}</td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}
