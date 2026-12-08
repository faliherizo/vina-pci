import { useTranslation } from "react-i18next";
import { Link } from "react-router";
import type { Alerte, InstallationAlerte, ParametresAlerte } from "../../domaine/modele/Alerte";
import { libelleValeur } from "../../domaine/regle/libelleValeur";

interface Proprietes {
  readonly alertes: readonly Alerte[];
  readonly parametres: ParametresAlerte;
  readonly installations: readonly InstallationAlerte[];
  readonly onAccuser: (alerte: Alerte, libelle: string) => void;
}

type ProprietesLigne = Omit<Proprietes, "alertes"> & { readonly alerte: Alerte };

/** Une alerte : agent, destination, mouvement ; l'accusé n'est proposé qu'en attente, sinon son auteur et sa date. */
function LigneAlerte({ alerte, parametres, installations, onAccuser }: ProprietesLigne) {
  const { t, i18n } = useTranslation();
  const moment = new Intl.DateTimeFormat(i18n.language, { dateStyle: "short", timeStyle: "short" });
  const agent = libelleValeur(parametres.agents, alerte.agentId, i18n.language);
  const destination = installations.find((installation) => installation.id === alerte.installationId)?.code ?? alerte.installationId;
  const libelle = t("alerte.action.accuser", { agent, installation: destination, moment: moment.format(new Date(alerte.moment)) });
  return (
    <tr>
      <td>{moment.format(new Date(alerte.emiseLe))}</td>
      <td>{agent}</td>
      <td>{destination}</td>
      <td>{t(`alerte.nature.${alerte.nature}`, { defaultValue: alerte.nature })} — {moment.format(new Date(alerte.moment))}</td>
      <td>
        {alerte.accuse === null ? <button type="button" onClick={() => onAccuser(alerte, libelle)}>{libelle}</button>
          : <p>{t("alerte.accusee", { par: alerte.accuse.par, le: moment.format(new Date(alerte.accuse.le)) })}</p>}
        <Link to={`/patients/${encodeURIComponent(alerte.patientId)}`}>{t("alerte.action.fiche")}</Link>
      </td>
    </tr>
  );
}

/** Alertes d'une page de la file, sans donnée nominative (règle 3) : la fiche du patient est un lien. */
export function TableauAlertes({ alertes, ...autres }: Proprietes) {
  const { t } = useTranslation();
  return (
    <table>
      <caption>{t("alerte.titre")}</caption>
      <thead>
        <tr>
          <th scope="col">{t("alerte.colonne.emise")}</th>
          <th scope="col">{t("alerte.colonne.agent")}</th>
          <th scope="col">{t("alerte.colonne.installation")}</th>
          <th scope="col">{t("alerte.colonne.mouvement")}</th>
          <th scope="col">{t("alerte.colonne.actions")}</th>
        </tr>
      </thead>
      <tbody>{alertes.map((alerte) => <LigneAlerte key={alerte.id} alerte={alerte} {...autres} />)}</tbody>
    </table>
  );
}
