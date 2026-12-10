import { useTranslation } from "react-i18next";
import { Link } from "react-router";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Indicateur, RangeeIndicateurs } from "../../../commun/ui/composant/Indicateurs";
import { PaginationSiLongue } from "../../../commun/ui/composant/PaginationSiLongue";
import { SANS_FILTRE, useListePaginee } from "../../../commun/ui/composant/useListePaginee";
import { useSynthesePlateforme } from "../../application/cas-utilisation/useLecturesPlateforme";
import type { AdoptionModule } from "../../domaine/modele/Locataire";

/** Tableau d'adoption : module (lien vers sa gestion), tenants où il est actif sur le total, socle signalé. */
function TableauAdoption({ modules, total }: { readonly modules: readonly AdoptionModule[]; readonly total: number }) {
  const { t } = useTranslation();
  const pages = useListePaginee(modules, SANS_FILTRE);
  return (
    <section aria-labelledby="titre-adoption">
      <h2 id="titre-adoption">{t("plateforme.ensemble.adoption")}</h2>
      <table>
        <caption>{t("plateforme.ensemble.tableauAdoption")}</caption>
        <thead>
          <tr>
            <th scope="col">{t("plateforme.modules.module")}</th>
            <th scope="col">{t("plateforme.ensemble.actifChez")}</th>
            <th scope="col">{t("plateforme.modules.etat")}</th>
          </tr>
        </thead>
        <tbody>
          {pages.visibles.map((module) => (
            <tr key={module.code}>
              <th scope="row">
                <Link to={`/plateforme/modules?module=${encodeURIComponent(module.code)}`}>
                  {t(`plateforme.module.${module.code}`, { defaultValue: module.code })}
                </Link>
              </th>
              <td>{t("plateforme.ensemble.surTotal", { nombre: module.locatairesActifs, total })}</td>
              <td>{t(module.estSocle ? "plateforme.modules.socle" : "plateforme.ensemble.parTenant")}</td>
            </tr>
          ))}
        </tbody>
      </table>
      <PaginationSiLongue libelle={t("plateforme.ensemble.tableauAdoption")} liste={pages} />
    </section>
  );
}

/** Vue d'ensemble de la console (ST-65, CA-4, UI-93) : tenants par statut, modules au catalogue, adoption de chaque module. */
export function PageVueEnsemble() {
  const { t } = useTranslation();
  const synthese = useSynthesePlateforme();
  const donnees = synthese.data;
  const valeur = (lire: (vue: NonNullable<typeof donnees>) => number) => (synthese.isError ? null : donnees === undefined ? undefined : lire(donnees));
  return (
    <main>
      <h1>{t("plateforme.ensemble.titre")}</h1>
      <p>{t("plateforme.ensemble.explication")}</p>
      {synthese.isError && <AlerteErreur erreur={synthese.error} />}
      <RangeeIndicateurs libelle={t("plateforme.ensemble.indicateurs")}>
        <Indicateur libelle={t("plateforme.ensemble.inscrits")} valeur={valeur((vue) => vue.locataires)} precision={t("plateforme.ensemble.precisionInscrits")} />
        <Indicateur libelle={t("plateforme.ensemble.actifs")} valeur={valeur((vue) => vue.actifs)} precision={t("plateforme.ensemble.precisionActifs")} />
        <Indicateur libelle={t("plateforme.ensemble.suspendus")} valeur={valeur((vue) => vue.suspendus)} precision={t("plateforme.ensemble.precisionSuspendus")} />
        <Indicateur libelle={t("plateforme.ensemble.modules")} valeur={valeur((vue) => vue.modules.length)} precision={t("plateforme.ensemble.precisionModules")} />
      </RangeeIndicateurs>
      <nav className="actions" aria-label={t("plateforme.ensemble.raccourcis")}>
        <Link to="/plateforme/locataires">{t("plateforme.ensemble.versRegistre")}</Link>
        <Link to="/plateforme/modules">{t("plateforme.ensemble.versModules")}</Link>
      </nav>
      {donnees !== undefined && <TableauAdoption modules={donnees.modules} total={donnees.locataires} />}
    </main>
  );
}
