import { LectureSeuleDossierOrigine, MentionDossierOrigine } from "../../../commun/ui/composant/MentionDossierOrigine";
import { OrigineReprise } from "../../../commun/ui/composant/OrigineReprise";
import { estDossierAbsorbe } from "../../../commun/domaine/regle/dossierOrigine";
import { useTranslation } from "react-i18next";
import type { ParametresAlerte, Portage } from "../../domaine/modele/Alerte";
import { libelleValeur } from "../../domaine/regle/libelleValeur";

interface Proprietes {
  readonly portages: readonly Portage[];
  readonly parametres: ParametresAlerte;
  readonly onLever: (portage: Portage, libelle: string) => void;
  /** Dossier consulté : un portage d'un dossier absorbé porte sa mention et n'est pas levé ici (ST-38 b). */
  readonly patient?: string | undefined;
}

/** Action de la ligne : levée d'un portage actif du dossier consulté ; lecture seule pour un dossier absorbé. */
function ActionPortage({ portage, agent, patient, onLever }: { readonly portage: Portage; readonly agent: string;
  readonly patient?: string | undefined; readonly onLever: Proprietes["onLever"] }) {
  const { t } = useTranslation();
  if (patient !== undefined && estDossierAbsorbe(patient, portage.patientId)) return <LectureSeuleDossierOrigine />;
  return <button type="button" onClick={() => onLever(portage, agent)}>{t("alerte.portage.lever", { agent })}</button>;
}

/** Portages du patient : la levée n'est proposée que pour un portage actif, sinon sa fin et son motif. */
export function TableauPortages({ portages, parametres, onLever, patient }: Proprietes) {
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
              <td>
                {agent} <MentionDossierOrigine patient={patient} origine={portage.patientId} />
                <OrigineReprise origine={portage.origine} />
              </td>
              <td>{portage.debut}</td>
              <td>{portage.declarePar}</td>
              <td>
                {portage.levee === null
                  ? <ActionPortage portage={portage} agent={agent} patient={patient} onLever={onLever} />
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
