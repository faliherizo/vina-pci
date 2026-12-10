import { useState } from "react";
import { useTranslation } from "react-i18next";
import { useSearchParams } from "react-router";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useLocatairesDuModule, useSynthesePlateforme } from "../../application/cas-utilisation/useLecturesPlateforme";
import type { AdoptionModule, LocataireDuModule } from "../../domaine/modele/Locataire";
import { CatalogueModules } from "../composant/CatalogueModules";
import { TableauLocatairesModule } from "../composant/TableauLocatairesModule";
import { ModaleBasculeModule } from "../modale/ModaleBasculeModule";

/** Module choisi : ses liens de dépendance, puis ses tenants paginés avec la bascule de chacun. */
function SectionModuleChoisi({ module }: { readonly module: AdoptionModule }) {
  const { t } = useTranslation();
  const [page, setPage] = useState(1);
  const [bascule, setBascule] = useState<LocataireDuModule | null>(null);
  const locataires = useLocatairesDuModule(module.code, page);
  const libelle = (code: string) => t(`plateforme.module.${code}`, { defaultValue: code });
  const liste = (codes: readonly string[]) => (codes.length === 0 ? t("plateforme.catalogue.aucun") : codes.map(libelle).join(", "));
  return (
    <section aria-labelledby="titre-module-choisi">
      <h2 id="titre-module-choisi">{libelle(module.code)}</h2>
      <dl>
        <dt>{t("plateforme.modules.requiert")}</dt><dd>{liste(module.dependances)}</dd>
        <dt>{t("plateforme.catalogue.requisPar")}</dt><dd>{liste(module.dependants)}</dd>
      </dl>
      {module.estSocle && <p>{t("plateforme.catalogue.explicationSocle")}</p>}
      {locataires.isPending && <p role="status">{t("commun.chargement")}</p>}
      {locataires.isError && <AlerteErreur erreur={locataires.error} />}
      {locataires.data?.total === 0 && <p>{t("plateforme.registre.aucun")}</p>}
      {locataires.data !== undefined && locataires.data.total > 0 && (
        <>
          <TableauLocatairesModule libelleModule={libelle(module.code)} locataires={locataires.data.elements} estSocle={module.estSocle}
            onBasculer={setBascule} />
          <Pagination libelle={t("plateforme.catalogue.tableau", { module: libelle(module.code) })} page={locataires.data.page}
            totalPages={locataires.data.totalPages} onChanger={setPage} />
        </>
      )}
      {bascule !== null && <ModaleBasculeModule module={module.code} locataire={bascule} onFermer={() => { setBascule(null); }} />}
    </section>
  );
}

/** Gestion des modules de la plateforme (ST-65, CA-5, UI-94) : catalogue par famille, puis tenants du module choisi (`?module=`). */
export function PageModules() {
  const { t } = useTranslation();
  const [parametres] = useSearchParams();
  const synthese = useSynthesePlateforme();
  const code = parametres.get("module");
  const choisi = synthese.data?.modules.find((module) => module.code === code);
  return (
    <main>
      <h1>{t("plateforme.catalogue.page")}</h1>
      <p>{t("plateforme.catalogue.explication")}</p>
      {synthese.isPending && <p role="status">{t("commun.chargement")}</p>}
      {synthese.isError && <AlerteErreur erreur={synthese.error} />}
      {synthese.data !== undefined && (
        <div className="modules-plateforme">
          <CatalogueModules modules={synthese.data.modules} total={synthese.data.locataires} choisi={choisi?.code ?? null} />
          {choisi === undefined
            ? <p className="invite">{t(code === null ? "plateforme.catalogue.choisir" : "plateforme.catalogue.introuvable")}</p>
            : <SectionModuleChoisi key={choisi.code} module={choisi} />}
        </div>
      )}
    </main>
  );
}
