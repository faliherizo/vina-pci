import { LectureSeuleDossierOrigine, MentionDossierOrigine } from "../../../commun/ui/composant/MentionDossierOrigine";
import { estDossierAbsorbe } from "../../../commun/domaine/regle/dossierOrigine";
import { useTranslation } from "react-i18next";
import type { Exposition, InstallationExposition, ParametresExposition, PrecisionsIntervention } from "../../domaine/modele/Exposition";
import { libelleValeur } from "../../domaine/regle/libelleValeur";

interface Proprietes {
  readonly expositions: readonly Exposition[];
  readonly parametres: ParametresExposition;
  readonly installations: readonly InstallationExposition[];
  readonly onRetirer: (exposition: Exposition, type: string) => void;
  /** Dossier consulté : une exposition d'un dossier absorbé porte sa mention et n'est pas retirée ici (ST-38 b). */
  readonly patient?: string | undefined;
}

/** Action de la ligne : retrait d'une exposition en place du dossier consulté ; lecture seule pour un dossier absorbé. */
function ActionExposition({ exposition, type, patient, onRetirer }: { readonly exposition: Exposition; readonly type: string;
  readonly patient?: string | undefined; readonly onRetirer: Proprietes["onRetirer"] }) {
  const { t } = useTranslation();
  if (patient !== undefined && estDossierAbsorbe(patient, exposition.patientId)) return <LectureSeuleDossierOrigine />;
  if (exposition.fin !== null) return null;
  return <button type="button" onClick={() => onRetirer(exposition, type)}>{t("exposition.action.retirer", { type })}</button>;
}

/** « Nom (code) · type » de l'intervention (ST-21) ; absent sans précision. */
function libelleIntervention(precisions: PrecisionsIntervention): string | null {
  const chirurgien = precisions.chirurgienCode === null ? null
    : `${precisions.chirurgienNom ?? ""} (${precisions.chirurgienCode})`.trim();
  const parties = [chirurgien, precisions.typeChirurgie].filter((partie): partie is string => partie !== null);
  return parties.length === 0 ? null : parties.join(" · ");
}

/** Expositions d'une page : type, installation, période et provenance ; le retrait n'est proposé qu'à une exposition en place. */
export function TableauExpositions({ expositions, parametres, installations, onRetirer, patient }: Proprietes) {
  const { t, i18n } = useTranslation();
  const moment = new Intl.DateTimeFormat(i18n.language, { dateStyle: "short", timeStyle: "short" });
  return (
    <table>
      <caption>{t("exposition.titre")}</caption>
      <thead>
        <tr>
          <th scope="col">{t("exposition.colonne.type")}</th>
          <th scope="col">{t("exposition.colonne.installation")}</th>
          <th scope="col">{t("exposition.colonne.periode")}</th>
          <th scope="col">{t("exposition.colonne.provenance")}</th>
          <th scope="col">{t("exposition.colonne.intervention")}</th>
          <th scope="col">{t("exposition.colonne.actions")}</th>
        </tr>
      </thead>
      <tbody>
        {expositions.map((exposition) => {
          const type = libelleValeur(parametres.types, exposition.typeId, i18n.language);
          return (
            <tr key={exposition.id}>
              <td>{type} <MentionDossierOrigine patient={patient} origine={exposition.patientId} /></td>
              <td>{installations.find((installation) => installation.id === exposition.installationId)?.code ?? exposition.installationId}</td>
              <td>{exposition.fin === null ? t("exposition.enPlace", { debut: moment.format(new Date(exposition.debut)) })
                : t("exposition.retiree", { debut: moment.format(new Date(exposition.debut)), fin: moment.format(new Date(exposition.fin)) })}</td>
              <td>{t(`exposition.provenance.${exposition.provenance}`, { defaultValue: exposition.provenance })}</td>
              <td>{libelleIntervention(exposition.precisions) ?? "—"}</td>
              <td><ActionExposition exposition={exposition} type={type} patient={patient} onRetirer={onRetirer} /></td>
            </tr>
          );
        })}
      </tbody>
    </table>
  );
}
