import { Link, Outlet, useMatches, type RouteObject } from "react-router";
import { useTranslation } from "react-i18next";
import { PageAlertes } from "../../alerte/ui/page/PageAlertes";
import { PageParametresAlerte } from "../../alerte/ui/page/PageParametresAlerte";
import { PagePortagesPatient } from "../../alerte/ui/page/PagePortagesPatient";
import { PageEclosion } from "../../eclosion/ui/page/PageEclosion";
import { PageEclosions } from "../../eclosion/ui/page/PageEclosions";
import { PageParametresEclosion } from "../../eclosion/ui/page/PageParametresEclosion";
import { IndicateurAlertesATraiter } from "../../alerte/ui/composant/IndicateursAlertes";
import { NavigationPrincipale, type GroupeNavigation } from "../../commun/ui/composant/NavigationPrincipale";
import { useMenuPrincipal } from "../../commun/ui/composant/useMenuPrincipal";
import { PageIntrouvable } from "../../commun/ui/page/PageIntrouvable";
import { PageTableauDeBord } from "../../commun/ui/page/PageTableauDeBord";
import { IndicateurEclosionsOuvertes, IndicateurSignaux } from "../../eclosion/ui/composant/IndicateursEclosions";
import { IndicateurExceptions } from "../../integration/ui/composant/IndicateursIntegration";
import { IndicateurCasSuivis } from "../../surveillance/ui/composant/IndicateursCas";
import { PageExports } from "../../analytique/ui/page/PageExports";
import { PageIndicateurs } from "../../analytique/ui/page/PageIndicateurs";
import { PageRapports } from "../../analytique/ui/page/PageRapports";
import { PageDenominateurs } from "../../exposition/ui/page/PageDenominateurs";
import { PageExpositionsPatient } from "../../exposition/ui/page/PageExpositionsPatient";
import { PageParametresExposition } from "../../exposition/ui/page/PageParametresExposition";
import { PageAcces } from "../../identite/ui/page/PageAcces";
import { PageIntegration } from "../../integration/ui/page/PageIntegration";
import { PageLaboratoire } from "../../laboratoire/ui/page/PageLaboratoire";
import { SectionParcours } from "../../parcours/ui/composant/SectionParcours";
import { PagePrecautions } from "../../precaution/ui/page/PagePrecautions";
import { PagePrecautionsPatient } from "../../precaution/ui/page/PagePrecautionsPatient";
import { PageCasPatient } from "../../surveillance/ui/page/PageCasPatient";
import { PageRegistreCas } from "../../surveillance/ui/page/PageRegistreCas";
import { PageSurveillance } from "../../surveillance/ui/page/PageSurveillance";
import { PageInstallations } from "../../organisation/ui/page/PageInstallations";
import { PageFichePatient } from "../../patient/ui/page/PageFichePatient";
import { PageRecherchePatients } from "../../patient/ui/page/PageRecherchePatients";
import { PageCatalogues } from "../../referentiel/ui/page/PageCatalogues";
import { PageTypesIdentifiant } from "../../referentiel/ui/page/PageTypesIdentifiant";

/** Groupes de la barre latérale, dans l'ordre des maquettes (UI-01 à UI-16) : seules les vues livrées y figurent. */
const GROUPES: readonly GroupeNavigation[] = [
  { cle: "ensemble", liens: [{ chemin: "/", libelle: "tableauDeBord" }] },
  { cle: "surveillance", liens: [{ chemin: "/surveillance/cas", libelle: "cas" }, { chemin: "/administration/surveillance", libelle: "surveillance" },
    { chemin: "/surveillance/denominateurs", libelle: "denominateurs" }] },
  { cle: "patients", liens: [{ chemin: "/patients", libelle: "patients" }, { chemin: "/alertes", libelle: "alertes" }] },
  { cle: "eclosions", liens: [{ chemin: "/eclosions", libelle: "eclosions" }] },
  { cle: "interoperabilite", liens: [{ chemin: "/administration/integration", libelle: "integration" },
    { chemin: "/administration/laboratoire", libelle: "laboratoire" }] },
  { cle: "analytique", liens: [{ chemin: "/analytique/rapports", libelle: "rapports" }, { chemin: "/analytique/exports", libelle: "exports" }] },
  { cle: "configuration", liens: [{ chemin: "/administration/catalogues", libelle: "catalogues" },
    { chemin: "/administration/types-identifiant", libelle: "typesIdentifiant" }, { chemin: "/administration/precautions", libelle: "precautions" },
    { chemin: "/administration/alertes", libelle: "parametresAlertes" }, { chemin: "/administration/eclosions", libelle: "parametresEclosions" },
    { chemin: "/administration/expositions", libelle: "parametresExpositions" }, { chemin: "/administration/indicateurs", libelle: "indicateurs" }] },
  { cle: "administration", liens: [{ chemin: "/administration/acces", libelle: "acces" },
    { chemin: "/administration/installations", libelle: "installations" }] },
];

/** Repères d'une route pour le fil d'Ariane : groupe de navigation et libellé de la vue. */
interface Reperes {
  readonly groupe: string;
  readonly vue: string;
}

/** Seules les routes de ce fichier portent un `handle`, toujours des repères. */
function estReperes(valeur: unknown): valeur is Reperes {
  return valeur !== undefined;
}

/** Fil d'Ariane des maquettes : Accueil / groupe / vue courante (annoncée par `aria-current`). */
function FilAriane() {
  const { t } = useTranslation();
  const reperes = useMatches().map((correspondance) => correspondance.handle).filter(estReperes).at(-1);
  if (reperes === undefined) return null;
  return (
    <nav aria-label={t("application.filAriane")} className="fil-ariane">
      <ol>
        <li><Link to="/">{t("application.accueil")}</Link></li>
        <li>{t(`application.groupe.${reperes.groupe}`)}</li>
        <li aria-current="page">{t(`application.${reperes.vue}`)}</li>
      </ol>
    </nav>
  );
}

/**
 * Gabarit des maquettes : bandeau (bouton « Menu »), barre latérale à sous-menus repliables, fil d'Ariane et contenu. Tout reste
 * dans le flux (aucun élément fixe ni collant) : sous 1024 px, la navigation repliée se déplie au-dessus du contenu.
 */
function Gabarit() {
  const { t } = useTranslation();
  const menu = useMenuPrincipal();
  return (
    <>
      <a className="lien-evitement" href="#contenu">{t("application.allerAuContenu")}</a>
      <header className="bandeau">
        <button type="button" className="bascule-menu" aria-expanded={menu.estOuvert} aria-controls="navigation-principale"
          onClick={menu.basculer}>
          <span className="icone-menu" aria-hidden="true" />
          {t("application.menu")}
        </button>
        <p>{t("application.titre")}</p>
      </header>
      <div className={menu.estOuvert ? "cadre" : "cadre cadre-replie"}>
        {menu.estOuvert && <NavigationPrincipale id="navigation-principale" groupes={GROUPES} onNaviguer={menu.apresNavigation} />}
        <div className="contenu" id="contenu" tabIndex={-1}>
          <FilAriane />
          <Outlet />
        </div>
      </div>
    </>
  );
}

const reperes = (groupe: string, vue: string): Reperes => ({ groupe, vue });

export const routes: RouteObject[] = [
  {
    element: <Gabarit />,
    children: [
      { path: "/", element: <PageTableauDeBord indicateurs={<><IndicateurCasSuivis /><IndicateurAlertesATraiter /><IndicateurEclosionsOuvertes />
        <IndicateurSignaux /><IndicateurExceptions /></>} />, handle: reperes("ensemble", "tableauDeBord") },
      { path: "/patients", element: <PageRecherchePatients />, handle: reperes("patients", "patients") },
      { path: "/patients/:id", element: <PageFichePatient complements={<><SectionParcours /><PagePrecautionsPatient /><PagePortagesPatient /><PageExpositionsPatient /><PageCasPatient /></>} />, handle: reperes("patients", "patients") },
      { path: "/surveillance/cas", element: <PageRegistreCas />, handle: reperes("surveillance", "cas") },
      { path: "/alertes", element: <PageAlertes />, handle: reperes("patients", "alertes") },
      { path: "/administration/alertes", element: <PageParametresAlerte />, handle: reperes("configuration", "parametresAlertes") },
      { path: "/eclosions", element: <PageEclosions />, handle: reperes("eclosions", "eclosions") },
      { path: "/eclosions/:id", element: <PageEclosion />, handle: reperes("eclosions", "eclosions") },
      { path: "/administration/eclosions", element: <PageParametresEclosion />, handle: reperes("configuration", "parametresEclosions") },
      { path: "/administration/types-identifiant", element: <PageTypesIdentifiant />, handle: reperes("configuration", "typesIdentifiant") },
      { path: "/administration/installations", element: <PageInstallations />, handle: reperes("administration", "installations") },
      { path: "/administration/catalogues", element: <PageCatalogues />, handle: reperes("configuration", "catalogues") },
      { path: "/administration/acces", element: <PageAcces />, handle: reperes("administration", "acces") },
      { path: "/administration/integration", element: <PageIntegration />, handle: reperes("interoperabilite", "integration") },
      { path: "/administration/laboratoire", element: <PageLaboratoire />, handle: reperes("interoperabilite", "laboratoire") },
      { path: "/administration/precautions", element: <PagePrecautions />, handle: reperes("configuration", "precautions") },
      { path: "/administration/surveillance", element: <PageSurveillance />, handle: reperes("surveillance", "surveillance") },
      { path: "/surveillance/denominateurs", element: <PageDenominateurs />, handle: reperes("surveillance", "denominateurs") },
      { path: "/administration/expositions", element: <PageParametresExposition />, handle: reperes("configuration", "parametresExpositions") },
      { path: "/analytique/rapports", element: <PageRapports />, handle: reperes("analytique", "rapports") },
      { path: "/analytique/exports", element: <PageExports />, handle: reperes("analytique", "exports") },
      { path: "/administration/indicateurs", element: <PageIndicateurs />, handle: reperes("configuration", "indicateurs") },
      { path: "*", element: <PageIntrouvable /> },
    ],
  },
];
