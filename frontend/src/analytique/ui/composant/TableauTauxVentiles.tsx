import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import type { LigneVentilee, ResultatVentile } from "../../domaine/modele/Analytique";
import { trancheAge } from "../../domaine/regle/libelleAnalytique";
import { PaginationSiLongue } from "../../../commun/ui/composant/PaginationSiLongue";
import { SANS_FILTRE, useListePaginee } from "../../../commun/ui/composant/useListePaginee";

/** « 18 à 64 ans », « 65 ans et plus » ; le code brut si sa forme est inconnue. */
function useLibelleTranche(): (code: string) => string {
  const { t } = useTranslation();
  return (code) => {
    const tranche = trancheAge(code);
    if (tranche === null) return code;
    return tranche.fin === null ? t("analytique.ventilation.trancheOuverte", { debut: tranche.debut })
      : t("analytique.ventilation.tranche", { debut: tranche.debut, fin: tranche.fin });
  };
}

/**
 * Libellé d'une ligne : période numérotée, tranche d'âge, médecin, chirurgien ou unité (nom et code), spécialité ou clientèle
 * traduite, type de chirurgie (code du tenant, sans traduction, ST-21), ou code non traduit.
 */
export function useLibelleLigne(axe: string): (ligne: LigneVentilee) => string {
  const { t, i18n } = useTranslation();
  const tranche = useLibelleTranche();
  return (ligne) => {
    if (ligne.periode !== null) return t("analytique.ventilation.periode", { ...ligne.periode });
    if (axe === "TRANCHE_AGE") return tranche(ligne.code);
    if (ligne.nom !== null) return t("analytique.ventilation.medecin", { nom: ligne.nom, code: ligne.code });
    if (axe === "TYPE_CHIRURGIE" || axe === "CHIRURGIEN") return ligne.code;
    if (Object.keys(ligne.libelles).length === 0) return t("analytique.ventilation.nonTraduit", { code: ligne.code });
    return libelleTraduit(ligne.libelles, i18n.language, ligne.code);
  };
}

/** Cas non attribués à une valeur de l'axe : comptés, sans taux. */
function PiedNonAttribues({ nombre }: { readonly nombre: number }) {
  const { t } = useTranslation();
  return (
    <tfoot>
      <tr>
        <th scope="row">{t("analytique.ventilation.nonAttribue")}</th>
        <td>{nombre}</td>
        <td colSpan={2}>{t("analytique.ventilation.sansTaux")}</td>
      </tr>
    </tfoot>
  );
}

/** Taux ventilé (ST-16 b, règles 9 et 10) : une ligne par valeur de l'axe, puis les cas non attribués, sans taux. */
export function TableauTauxVentiles({ ventile }: { readonly ventile: ResultatVentile }) {
  const { t } = useTranslation();
  const libelle = useLibelleLigne(ventile.axe);
  const multiplicateur = ventile.global.indicateur.formule.multiplicateur;
  const pages = useListePaginee(ventile.lignes, SANS_FILTRE);
  return (
    <>
      <table>
        <caption>{t("analytique.ventilation.titre", { axe: t(`analytique.ventilation.axes.${ventile.axe}`) })}</caption>
        <thead>
          <tr>
            <th scope="col">{t(`analytique.ventilation.axes.${ventile.axe}`)}</th>
            <th scope="col">{t("analytique.resultat.numerateur")}</th>
            <th scope="col">{t("analytique.resultat.denominateur")}</th>
            <th scope="col">{t("analytique.resultat.valeur")}</th>
          </tr>
        </thead>
        <tbody>
          {ventile.lignes.length === 0 && <tr><td colSpan={4}>{t("analytique.ventilation.aucune")}</td></tr>}
          {pages.visibles.map((ligne) => (
            <tr key={ligne.cle}>
              <th scope="row">{libelle(ligne)}</th>
              <td>{ligne.numerateur}</td>
              <td>{ligne.denominateur}</td>
              <td>{ligne.valeur === null ? t("analytique.resultat.nonCalculable")
                : t("analytique.resultat.taux", { valeur: ligne.valeur, multiplicateur })}</td>
            </tr>
          ))}
        </tbody>
        {ventile.nonAttribues > 0 && <PiedNonAttribues nombre={ventile.nonAttribues} />}
      </table>
      <PaginationSiLongue liste={pages} libelle={t("analytique.ventilation.titre", { axe: t(`analytique.ventilation.axes.${ventile.axe}`) })} />
    </>
  );
}
