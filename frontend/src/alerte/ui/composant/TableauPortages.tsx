import { useTranslation } from "react-i18next";
import type { ParametresAlerte, Portage } from "../../domaine/modele/Alerte";
import { libelleValeur } from "../../domaine/regle/libelleValeur";

interface Proprietes {
  readonly portages: readonly Portage[];
  readonly parametres: ParametresAlerte;
  readonly onLever: (portage: Portage, libelle: string) => void;
}

/** Portages du patient : la levée n'est proposée que pour un portage actif, sinon sa fin et son motif. */
export function TableauPortages({ portages, parametres, onLever }: Proprietes) {
  const { t, i18n } = useTranslation();
  return (
    <table>
      <caption>{t("alerte.portage.titre")}</caption>
      <thead>
        <tr>
          <th scope="col">{t("alerte.portage.agent")}</th>
          <th scope="col">{t("alerte.portage.debut")}</th>
          <th scope="col">{t("alerte.portage.declarePar")}</th>
          <th scope="col">{t("alerte.colonne.etat")}</th>
        </tr>
      </thead>
      <tbody>
        {portages.map((portage) => {
          const agent = libelleValeur(parametres.agents, portage.agentId, i18n.language);
          return (
            <tr key={portage.id}>
              <td>{agent}</td>
              <td>{portage.debut}</td>
              <td>{portage.declarePar}</td>
              <td>
                {portage.levee === null
                  ? <button type="button" onClick={() => onLever(portage, agent)}>{t("alerte.portage.lever", { agent })}</button>
                  : t("alerte.portage.leve", { fin: portage.levee.fin,
                    motif: libelleValeur(parametres.motifsFin, portage.levee.motifFinId, i18n.language) })}
              </td>
            </tr>
          );
        })}
      </tbody>
    </table>
  );
}
