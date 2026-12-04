import { useTranslation } from "react-i18next";
import { Link } from "react-router";
import type {
  DiagnosticAuDeces, InstallationMortalite, LigneMortalite, PortageAuDeces, TotauxMortalite, ValeurLibellee,
} from "../../domaine/modele/Mortalite";
import { libelleInstallation, libelleValeur } from "../../domaine/regle/libelleMortalite";

/** Totaux de toute la période (règle 4) : décès, associés à une infection nosocomiale, attribuables. */
export function TotauxRapportMortalite({ totaux }: { readonly totaux: TotauxMortalite }) {
  const { t } = useTranslation();
  return (
    <div role="group" aria-label={t("mortalite.rapport.totaux")}>
      <dl>
        <div><dt>{t("mortalite.rapport.total.deces")}</dt><dd>{totaux.deces}</dd></div>
        <div><dt>{t("mortalite.rapport.total.associes")}</dt><dd>{totaux.associes}</dd></div>
        <div><dt>{t("mortalite.rapport.total.attribuables")}</dt><dd>{totaux.attribuables}</dd></div>
      </dl>
    </div>
  );
}

function Portages({ portages, agents }: { readonly portages: readonly PortageAuDeces[]; readonly agents: readonly ValeurLibellee[] }) {
  const { t, i18n } = useTranslation();
  if (portages.length === 0) return t("mortalite.rapport.aucun");
  return (
    <ul>
      {portages.map((portage) => (
        <li key={`${portage.agentId}-${portage.debut}`}>
          {t("mortalite.rapport.portage", { agent: libelleValeur(agents, portage.agentId, i18n.language), debut: portage.debut })}
        </li>
      ))}
    </ul>
  );
}

function Diagnostics({ diagnostics, programmes }: { readonly diagnostics: readonly DiagnosticAuDeces[]; readonly programmes: readonly ValeurLibellee[] }) {
  const { t, i18n } = useTranslation();
  if (diagnostics.length === 0) return t("mortalite.rapport.aucun");
  return (
    <ul>
      {diagnostics.map((diagnostic) => (
        <li key={diagnostic.casId}>
          {t("mortalite.rapport.diagnostic", { programme: libelleValeur(programmes, diagnostic.programmeId, i18n.language), debut: diagnostic.debut })}
          {diagnostic.estNosocomial && <strong>{` · ${t("mortalite.rapport.nosocomial")}`}</strong>}
        </li>
      ))}
    </ul>
  );
}

/** Clés des colonnes du détail (`mortalite.rapport.colonne.*`), dans l'ordre de la maquette UI-71. */
const COLONNES = ["date", "installation", "cause", "imputabilite", "porteur", "diagnostic", "lien"] as const;

interface Proprietes {
  readonly lignes: readonly LigneMortalite[];
  readonly installations: readonly InstallationMortalite[];
  readonly agents: readonly ValeurLibellee[];
  readonly programmes: readonly ValeurLibellee[];
}

/**
 * Décès de la page (A.4.8) : cause (« à compléter » si l'ADT ne l'a pas transmise, ST-34), statut de porteur et diagnostic ; une date
 * reçue de l'ADT le dit en toutes lettres ; la fiche s'ouvre selon les droits, sans nom affiché (règle 6).
 */
export function TableauRapportMortalite({ lignes, installations, agents, programmes }: Proprietes) {
  const { t } = useTranslation();
  return (
    <table>
      <caption>{t("mortalite.rapport.detail")}</caption>
      <thead>
        <tr>
          {COLONNES.map((colonne) => (
            <th key={colonne} scope="col">{t(`mortalite.rapport.colonne.${colonne}`)}</th>
          ))}
        </tr>
      </thead>
      <tbody>
        {lignes.map(({ deces, portages, diagnostics }) => (
          <tr key={deces.id}>
            <th scope="row">
              {deces.date}
              {deces.origine.date === "INTERFACE" && <span>{` · ${t("mortalite.rapport.recuAdt")}`}</span>}
            </th>
            <td>{libelleInstallation(installations, deces.installationId)}</td>
            <td>{deces.cause ?? t("mortalite.causeACompleter")}</td>
            <td>{t(`mortalite.imputabilite.${deces.imputabilite}`, { defaultValue: deces.imputabilite })}</td>
            <td><Portages portages={portages} agents={agents} /></td>
            <td><Diagnostics diagnostics={diagnostics} programmes={programmes} /></td>
            <td><Link to={`/patients/${encodeURIComponent(deces.patientId)}`}>{t("mortalite.rapport.voirFiche", { date: deces.date })}</Link></td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}
