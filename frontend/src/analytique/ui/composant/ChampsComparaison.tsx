import { useId } from "react";
import { useTranslation } from "react-i18next";
import { ChampSelection, type OptionSelection } from "../../../commun/ui/composant/ChampSelection";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import type { InstallationAnalytique, ModeComparaisonCourbe } from "../../domaine/modele/Analytique";
import { libelleInstallation } from "../../domaine/regle/libelleAnalytique";

/** Modes proposés, dans l'ordre d'affichage (A.7.4, ST-35). */
export const MODES_COMPARAISON: readonly ModeComparaisonCourbe[] = ["AUCUNE", "PROGRAMME", "ANNEE_PRECEDENTE", "INSTALLATIONS"];

interface ProprietesMode {
  readonly mode: ModeComparaisonCourbe;
  readonly onChanger: (mode: ModeComparaisonCourbe) => void;
}

/** Liste native « Comparer avec » : le choix fait paraître les champs propres au mode. */
export function ChampModeComparaison({ mode, onChanger }: ProprietesMode) {
  const { t } = useTranslation();
  const id = useId();
  return (
    <div className="champ">
      <label htmlFor={id}>{t("analytique.courbe.comparaison.mode")}</label>
      <select id={id} name="mode" value={mode}
        onChange={(evenement) => { onChanger(MODES_COMPARAISON.find((candidat) => candidat === evenement.target.value) ?? "AUCUNE"); }}>
        {MODES_COMPARAISON.map((valeur) => <option key={valeur} value={valeur}>{t(`analytique.courbe.comparaison.modes.${valeur}`)}</option>)}
      </select>
    </div>
  );
}

interface ProprietesInstallations {
  readonly installations: readonly InstallationAnalytique[];
  readonly erreur: unknown;
}

/** Cases à cocher des installations de la portée (de 2 à 50, ST-72) ; l'erreur de l'API sur `installationId` est reliée au groupe. */
export function ChampInstallationsComparees({ installations, erreur }: ProprietesInstallations) {
  const { t } = useTranslation();
  const id = useId();
  const code = erreur instanceof ErreurApi ? erreur.erreurDuChamp("installationId") : undefined;
  return (
    <fieldset className="champ-formulaire" aria-describedby={code === undefined ? undefined : `${id}-erreur`}>
      <legend>{t("analytique.courbe.comparaison.installations")}</legend>
      {installations.map((installation) => (
        <label key={installation.id} className="case">
          <input type="checkbox" name="installationsComparees" value={installation.id} />
          {libelleInstallation(installations, installation.id)}
        </label>
      ))}
      {code !== undefined && <p id={`${id}-erreur`} className="erreur-champ">{t(`commun.erreur.${code}`)}</p>}
    </fieldset>
  );
}

interface ProprietesProgramme {
  readonly programmes: readonly OptionSelection[];
}

/** Programme dont la courbe est comparée à la courbe demandée, même période et même installation (A.7.4). */
export function ChampProgrammeCompare({ programmes }: ProprietesProgramme) {
  const { t } = useTranslation();
  return <ChampSelection libelle={t("analytique.courbe.comparaison.programme")} nom="programmeCompareId" optionVide={t("analytique.choisir")}
    options={programmes} erreur={null} />;
}
