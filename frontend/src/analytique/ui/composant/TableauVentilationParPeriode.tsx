import { useId, useMemo } from "react";
import { useTranslation } from "react-i18next";
import type { LigneVentilee, VentilationParPeriode } from "../../domaine/modele/Analytique";
import { rangeesCroisees, type RangeeCroisee } from "../../domaine/regle/rangeesCroisees";
import { PaginationSiLongue } from "../../../commun/ui/composant/PaginationSiLongue";
import { SANS_FILTRE, useListePaginee } from "../../../commun/ui/composant/useListePaginee";
import { useLibelleLigne } from "./TableauTauxVentiles";

/** Contenu d'une cellule : taux et nombre de cas, « non calculable » sans dénominateur, « aucune donnée » sans ligne (H-2). */
function useCellule(): (ligne: Pick<LigneVentilee, "numerateur" | "valeur"> | null) => string {
  const { t } = useTranslation();
  return (ligne) => {
    if (ligne === null) return t("analytique.ventilation.absente");
    if (ligne.valeur === null) return t("analytique.ventilation.celluleNonCalculable", { numerateur: ligne.numerateur });
    return t("analytique.ventilation.cellule", { valeur: ligne.valeur, numerateur: ligne.numerateur });
  };
}

/** En-tête : l'axe, l'exercice, puis chaque période. */
function EnTete({ croisement }: { readonly croisement: VentilationParPeriode }) {
  const { t } = useTranslation();
  return (
    <thead>
      <tr>
        <th scope="col">{t(`analytique.ventilation.axes.${croisement.exercice.axe}`)}</th>
        <th scope="col">{t("analytique.ventilation.colonneExercice")}</th>
        {croisement.periodes.map((colonne) => (
          <th scope="col" key={colonne.periode.numero}>{t("analytique.ventilation.colonnePeriode", { ...colonne.periode })}</th>
        ))}
      </tr>
    </thead>
  );
}

/** Pied : le taux global de l'exercice puis de chaque période, sur toutes les rangées et non sur la seule page affichée. */
function PiedGlobal({ globaux }: { readonly globaux: readonly VentilationParPeriode["exercice"]["global"][] }) {
  const { t } = useTranslation();
  const cellule = useCellule();
  return (
    <tfoot>
      <tr>
        <th scope="row">{t("analytique.ventilation.tauxGlobal")}</th>
        {globaux.map((global) => <td key={`${global.debut}-${global.fin}`}>{cellule(global)}</td>)}
      </tr>
    </tfoot>
  );
}

/** Corps : une rangée par valeur de l'axe de la page affichée ; pied : le taux global de l'exercice et de chaque période. */
function Rangees({ croisement, rangees }: { readonly croisement: VentilationParPeriode; readonly rangees: readonly RangeeCroisee[] }) {
  const { t } = useTranslation();
  const libelle = useLibelleLigne(croisement.exercice.axe);
  const cellule = useCellule();
  const globaux = [croisement.exercice.global, ...croisement.periodes.map((colonne) => colonne.ventilation.global)];
  return (
    <>
      <tbody>
        {rangees.length === 0 && <tr><td colSpan={globaux.length + 1}>{t("analytique.ventilation.aucune")}</td></tr>}
        {rangees.map((rangee) => (
          <tr key={rangee.valeur.cle}>
            <th scope="row">{libelle(rangee.valeur)}</th>
            <td>{cellule(rangee.exercice)}</td>
            {rangee.periodes.map((ligne, rang) => <td key={croisement.periodes[rang]?.periode.numero}>{cellule(ligne)}</td>)}
          </tr>
        ))}
      </tbody>
      <PiedGlobal globaux={globaux} />
    </>
  );
}

/**
 * Taux ventilé croisé avec les périodes financières (ST-27) : une rangée par valeur de l'axe, la colonne de l'exercice puis une colonne
 * par période. Défilable dans sa région, jamais la page.
 */
export function TableauVentilationParPeriode({ croisement }: { readonly croisement: VentilationParPeriode }) {
  const { t } = useTranslation();
  const titre = useId();
  const rangees = useMemo(() => rangeesCroisees(croisement), [croisement]);
  const pages = useListePaginee(rangees, SANS_FILTRE);
  return (
    <>
      {/* La pagination reste hors de la région défilante : elle ne défile pas avec les colonnes. */}
      <div className="defilement-horizontal" role="region" aria-labelledby={titre}
        // eslint-disable-next-line jsx-a11y/no-noninteractive-tabindex -- région défilable : focalisable pour défiler au clavier (WCAG 2.1.1)
        tabIndex={0}>
        <table>
          <caption id={titre}>
            {t("analytique.ventilation.titreCroise", { axe: t(`analytique.ventilation.axes.${croisement.exercice.axe}`) })}
            {" "}
            {t("analytique.ventilation.lectureCellule", { multiplicateur: croisement.exercice.global.indicateur.formule.multiplicateur })}
          </caption>
          <EnTete croisement={croisement} />
          <Rangees croisement={croisement} rangees={pages.visibles} />
        </table>
      </div>
      <PaginationSiLongue liste={pages}
        libelle={t("analytique.ventilation.listeCroisee", { axe: t(`analytique.ventilation.axes.${croisement.exercice.axe}`) })} />
    </>
  );
}
