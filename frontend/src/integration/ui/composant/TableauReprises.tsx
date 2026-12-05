import { useTranslation } from "react-i18next";
import type { Reprise } from "../../domaine/modele/Integration";
import { useFormatTaux } from "./useFormatTaux";

interface Proprietes {
  readonly reprises: readonly Reprise[];
  readonly onAfficher: (reprise: Reprise) => void;
}

const COLONNES = ["chargeLe", "nature", "lues", "reprises", "doublons", "rejetees", "tauxRejet", "action"] as const;

/** Ligne d'une reprise : volumes et bouton qui rouvre son rapport, nommé par la date de la reprise. */
function LigneReprise({ reprise, onAfficher }: { readonly reprise: Reprise; readonly onAfficher: (reprise: Reprise) => void }) {
  const { t, i18n } = useTranslation();
  const formatTaux = useFormatTaux();
  const charge = new Intl.DateTimeFormat(i18n.language, { dateStyle: "medium", timeStyle: "short" }).format(new Date(reprise.chargeLe));
  return (
    <tr>
      <td>{charge}</td>
      <td>{t(`integration.reprise.natures.${reprise.nature}`, { defaultValue: reprise.nature })}</td>
      <td>{reprise.lues}</td>
      <td>{reprise.reprises}</td>
      <td>{reprise.doublons}</td>
      <td>{reprise.rejetees}</td>
      <td>{formatTaux(reprise.tauxRejet)}</td>
      <td>
        <button type="button" onClick={() => { onAfficher(reprise); }}
          aria-label={t("integration.reprise.afficherLibelle", { date: charge })}>{t("integration.reprise.afficher")}</button>
      </td>
    </tr>
  );
}

/**
 * Historique des reprises (ST-47, UI-91), du plus récent au plus ancien ; chaque rapport se rouvre avec ses lignes rejetées. Huit
 * colonnes : le tableau défile dans sa région (focalisable au clavier) sur téléphone, la page jamais.
 */
export function TableauReprises({ reprises, onAfficher }: Proprietes) {
  const { t } = useTranslation();
  return (
    // eslint-disable-next-line jsx-a11y/no-noninteractive-tabindex -- région défilable : focalisable pour défiler au clavier (WCAG 2.1.1)
    <div className="defilement-horizontal" role="region" aria-label={t("integration.reprise.tableauDefilable")} tabIndex={0}>
    <table>
      <caption>{t("integration.reprise.historique")}</caption>
      <thead>
        <tr>{COLONNES.map((colonne) => <th key={colonne} scope="col">{t(`integration.reprise.${colonne}`)}</th>)}</tr>
      </thead>
      <tbody>
        {reprises.map((reprise) => <LigneReprise key={reprise.id} reprise={reprise} onAfficher={onAfficher} />)}
      </tbody>
    </table>
    </div>
  );
}
