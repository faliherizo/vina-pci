import { useId, useState } from "react";
import { useTranslation } from "react-i18next";
import { Link } from "react-router";
import type { AdoptionModule } from "../../domaine/modele/Locataire";
import { familleDuModule, ORDRE_FAMILLES } from "../../domaine/regle/familleDuModule";

interface Proprietes {
  readonly modules: readonly AdoptionModule[];
  readonly total: number;
  readonly choisi: string | null;
}

/**
 * Catalogue des modules (ST-65, CA-5, UI-94) : une liste par famille, filtrable sur le libellé ou le code ; chaque module mène à ses
 * tenants. Le catalogue est borné par le code (une vingtaine de modules) : aucune pagination.
 */
export function CatalogueModules({ modules, total, choisi }: Proprietes) {
  const { t } = useTranslation();
  const id = useId();
  const [filtre, setFiltre] = useState("");
  const libelle = (code: string) => t(`plateforme.module.${code}`, { defaultValue: code });
  const motif = filtre.trim().toLowerCase();
  const retenus = modules.filter((module) => `${libelle(module.code)} ${module.code}`.toLowerCase().includes(motif));
  return (
    <section aria-labelledby={`${id}-titre`}>
      <h2 id={`${id}-titre`}>{t("plateforme.catalogue.titre")}</h2>
      <div className="champ">
        <label htmlFor={`${id}-filtre`}>{t("plateforme.catalogue.filtrer")}</label>
        <input id={`${id}-filtre`} type="search" value={filtre} onChange={(evenement) => { setFiltre(evenement.currentTarget.value); }} />
      </div>
      <p role="status">{t("plateforme.catalogue.retenus", { nombre: retenus.length, total: modules.length })}</p>
      {ORDRE_FAMILLES.map((famille) => {
        const membres = retenus.filter((module) => familleDuModule(module.code, module.estSocle) === famille);
        if (membres.length === 0) return null;
        return (
          <div key={famille} className="famille-modules">
            <h3 id={`${id}-${famille}`}>{t(`plateforme.familles.${famille}`)}</h3>
            <ul aria-labelledby={`${id}-${famille}`}>
              {membres.map((module) => (
                <li key={module.code}>
                  <Link to={`/plateforme/modules?module=${encodeURIComponent(module.code)}`}
                    aria-current={module.code === choisi ? "true" : undefined}>{libelle(module.code)}</Link>
                  {" "}<span>{t("plateforme.ensemble.surTotal", { nombre: module.locatairesActifs, total })}</span>
                </li>
              ))}
            </ul>
          </div>
        );
      })}
    </section>
  );
}
