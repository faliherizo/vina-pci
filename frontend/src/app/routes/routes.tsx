import { useRef } from "react";
import { Link, Navigate, Outlet, useMatches, type RouteObject } from "react-router";
import { useEstOperateurPlateforme } from "../../commun/ui/composant/useEstOperateurPlateforme";
import { useTableauxDefilables } from "../../commun/ui/composant/useTableauxDefilables";
import { BoutonDeconnexion } from "../../commun/ui/composant/BoutonDeconnexion";
import { BoutonTheme } from "../../commun/ui/composant/BoutonTheme";
import { PageMonEspace } from "../../commun/ui/page/PageMonEspace";
import { cleAide } from "../../configuration/domaine/regle/aide";
import { BoutonAide } from "../../configuration/ui/composant/BoutonAide";
import { PageAide } from "../../configuration/ui/page/PageAide";
import { PageAidesTenant } from "../../configuration/ui/page/PageAidesTenant";
import { GardeSession } from "../../commun/ui/composant/GardeSession";
import { PageConnexion } from "../../identite/ui/page/PageConnexion";
import { PageRetourOrganisation } from "../../identite/ui/page/PageRetourOrganisation";
import { RenouvellementSession } from "../../identite/ui/composant/RenouvellementSession";
import { useTranslation } from "react-i18next";
import { PageAlertes } from "../../alerte/ui/page/PageAlertes";
import { PageParametresAlerte } from "../../alerte/ui/page/PageParametresAlerte";
import { PagePortagesPatient } from "../../alerte/ui/page/PagePortagesPatient";
import { PageContactsPatient } from "../../alerte/ui/page/PageContactsPatient";
import { PageEclosion } from "../../eclosion/ui/page/PageEclosion";
import { PageEclosions } from "../../eclosion/ui/page/PageEclosions";
import { PageParametresEclosion } from "../../eclosion/ui/page/PageParametresEclosion";
import { IndicateurAlertesATraiter, IndicateurAlertesEmises } from "../../alerte/ui/composant/IndicateursAlertes";
import { NavigationPrincipale, type GroupeNavigation } from "../../commun/ui/composant/NavigationPrincipale";
import { useMenuPrincipal } from "../../commun/ui/composant/useMenuPrincipal";
import { PageIntrouvable } from "../../commun/ui/page/PageIntrouvable";
import { PageTableauDeBord } from "../../commun/ui/page/PageTableauDeBord";
import { IndicateurEclosionsOuvertes, IndicateurSignaux } from "../../eclosion/ui/composant/IndicateursEclosions";
import { IndicateurConnecteursActifs, IndicateurExceptions } from "../../integration/ui/composant/IndicateursIntegration";
import { IndicateurCasSuivis } from "../../surveillance/ui/composant/IndicateursCas";
import { PageJournal } from "../../audit/ui/page/PageJournal";
import { IndicateursConfigures } from "../../configuration/ui/composant/IndicateursConfigures";
import { usePermissions } from "../../configuration/ui/composant/usePermissions";
import { PageFormulaires } from "../../configuration/ui/page/PageFormulaires";
import { PageAlertesComplication } from "../../evenement/ui/page/PageAlertesComplication";
import { PageEvenementsPatient } from "../../evenement/ui/page/PageEvenementsPatient";
import { PageParametresTableauDeBord } from "../../configuration/ui/page/PageParametresTableauDeBord";
import { PageExports } from "../../analytique/ui/page/PageExports";
import { PageIndicateurs } from "../../analytique/ui/page/PageIndicateurs";
import { PageCalendrierFinancier } from "../../analytique/ui/page/PageCalendrierFinancier";
import { PageRapports } from "../../analytique/ui/page/PageRapports";
import { PageDenominateurs } from "../../exposition/ui/page/PageDenominateurs";
import { PageExpositionsPatient } from "../../exposition/ui/page/PageExpositionsPatient";
import { PageParametresExposition } from "../../exposition/ui/page/PageParametresExposition";
import { PageAcces } from "../../identite/ui/page/PageAcces";
import { PageIntegration } from "../../integration/ui/page/PageIntegration";
import { PageMigration } from "../../integration/ui/page/PageMigration";
import { PageReprise } from "../../integration/ui/page/PageReprise";
import { PageLaboratoire } from "../../laboratoire/ui/page/PageLaboratoire";
import { SectionParcours } from "../../parcours/ui/composant/SectionParcours";
import { PagePrecautions } from "../../precaution/ui/page/PagePrecautions";
import { PagePrecautionsPatient } from "../../precaution/ui/page/PagePrecautionsPatient";
import { PageCasPatient } from "../../surveillance/ui/page/PageCasPatient";
import { PageRegistreCas } from "../../surveillance/ui/page/PageRegistreCas";
import { PageSurveillance } from "../../surveillance/ui/page/PageSurveillance";
import { PageInstallations } from "../../organisation/ui/page/PageInstallations";
import { PageFichePatient } from "../../patient/ui/page/PageFichePatient";
import { PageDecesPatient } from "../../mortalite/ui/page/PageDecesPatient";
import { PageRapportMortalite } from "../../mortalite/ui/page/PageRapportMortalite";
import { PageClesExtraction } from "../../extraction/ui/page/PageClesExtraction";
import { PageComptesOdbc } from "../../extraction/ui/page/PageComptesOdbc";
import { PageRapportEvenements } from "../../evenement/ui/page/PageRapportEvenements";
import { PageReadmissions } from "../../parcours/ui/page/PageReadmissions";
import { PageRendezVousAttendus } from "../../parcours/ui/page/PageRendezVousAttendus";
import { PageSejours } from "../../parcours/ui/page/PageSejours";
import { PageParametresPatient } from "../../patient/ui/page/PageParametresPatient";
import { PageRecherchePatients } from "../../patient/ui/page/PageRecherchePatients";
import { PageEvenementSecurite } from "../../incident/ui/page/PageEvenementSecurite";
import { PageSecurite } from "../../incident/ui/page/PageSecurite";
import { PageLocataire } from "../../locataire/ui/page/PageLocataire";
import { PageLocataires } from "../../locataire/ui/page/PageLocataires";
import { PageFacturation } from "../../locataire/ui/page/PageFacturation";
import { PageArrets } from "../../locataire/ui/page/PageArrets";
import { PageModules } from "../../locataire/ui/page/PageModules";
import { PageVueEnsemble } from "../../locataire/ui/page/PageVueEnsemble";
import { BandeauArret } from "../../locataire/ui/composant/BandeauArret";
import { IndicateurAvis } from "../../notification/ui/composant/IndicateurAvis";
import { PageAvis } from "../../notification/ui/page/PageAvis";
import { PageOffres } from "../../locataire/ui/page/PageOffres";
import { PageErreurInattendue } from "../../commun/ui/page/PageErreurInattendue";
import { PagePreuves } from "../../audit/ui/page/PagePreuves";
import { PagePortabilite } from "../../portabilite/ui/page/PagePortabilite";
import { PageArchives } from "../../retention/ui/page/PageArchives";
import { PageRetention } from "../../retention/ui/page/PageRetention";
import { PageDeclarationsASaisir } from "../../transmission/ui/page/PageDeclarationsASaisir";
import { PageTransmissions } from "../../transmission/ui/page/PageTransmissions";
import { PageNotifications } from "../../notification/ui/page/PageNotifications";
import { PageCatalogues } from "../../referentiel/ui/page/PageCatalogues";
import { PageTypesIdentifiant } from "../../referentiel/ui/page/PageTypesIdentifiant";
import { BoutonSignalement } from "../../soutien/ui/composant/BoutonSignalement";
import { PageBilletPlateforme } from "../../soutien/ui/page/PageBilletPlateforme";
import { PageBilletsPlateforme } from "../../soutien/ui/page/PageBilletsPlateforme";
import { PageMesBillets } from "../../soutien/ui/page/PageMesBillets";
import { PageMonBillet } from "../../soutien/ui/page/PageMonBillet";

/** Groupes de la barre latérale, dans l'ordre des maquettes (UI-01 à UI-16) : seules les vues livrées y figurent. */
const GROUPES: readonly GroupeNavigation[] = [
  { cle: "ensemble", liens: [{ chemin: "/", libelle: "tableauDeBord" }, { chemin: "/aide", libelle: "aide" },
    { chemin: "/soutien/billets", libelle: "mesBillets" }, { chemin: "/mon-espace", libelle: "monEspace" }] },
  { cle: "plateforme", liens: [{ chemin: "/plateforme", libelle: "vueEnsemble", permission: "plateforme.locataires.lire" },
    { chemin: "/plateforme/locataires", libelle: "locataires", permission: "plateforme.locataires.lire" },
    { chemin: "/plateforme/modules", libelle: "modulesPlateforme", permission: "plateforme.locataires.lire" },
    { chemin: "/plateforme/offres", libelle: "offres", permission: "plateforme.offres.lire" },
    { chemin: "/plateforme/facturation", libelle: "facturation", permission: "plateforme.facturation.lire" },
    { chemin: "/plateforme/arrets", libelle: "arrets", permission: "plateforme.arrets.lire" },
    { chemin: "/plateforme/billets", libelle: "billetsSoutien", permission: "plateforme.soutien.lire" }] },
  { cle: "surveillance", liens: [{ chemin: "/surveillance/cas", libelle: "cas", permission: "surveillance.lire" }, { chemin: "/administration/surveillance", libelle: "surveillance", permission: "surveillance.lire" },
    { chemin: "/surveillance/denominateurs", libelle: "denominateurs", permission: "exposition.lire" },
    { chemin: "/surveillance/declarations-a-saisir", libelle: "declarationsASaisir", permission: "transmission.saisir" }] },
  { cle: "patients", liens: [{ chemin: "/patients", libelle: "patients", permission: "patient.lire" }, { chemin: "/alertes", libelle: "alertes", permission: "alerte.lire" },
    { chemin: "/parcours/sejours", libelle: "sejours", permission: "parcours.lire" },
    { chemin: "/parcours/readmissions", libelle: "readmissions", permission: "parcours.lire" },
    { chemin: "/parcours/rendez-vous-attendus", libelle: "rendezVousAttendus", permission: "parcours.lire" }] },
  { cle: "eclosions", liens: [{ chemin: "/eclosions", libelle: "eclosions", permission: "eclosion.lire" }] },
  { cle: "interoperabilite", liens: [{ chemin: "/administration/integration", libelle: "integration", permission: "integration.lire" },
    { chemin: "/administration/laboratoire", libelle: "laboratoire", permission: "laboratoire.lire" },
    { chemin: "/administration/transmissions", libelle: "transmissions", permission: "transmission.administrer" },
    { chemin: "/administration/migration", libelle: "migration", permission: "integration.migrer" },
    { chemin: "/administration/reprise", libelle: "reprise", permission: "integration.migrer" }] },
  { cle: "analytique", liens: [{ chemin: "/analytique/rapports", libelle: "rapports", permission: "analytique.lire" }, { chemin: "/analytique/exports", libelle: "exports", permission: "analytique.lire" },
    { chemin: "/analytique/evenements", libelle: "rapportEvenements", permission: "evenement.lire" },
    { chemin: "/analytique/mortalite", libelle: "rapportMortalite", permission: "mortalite.lire" },
    { chemin: "/analytique/extraction", libelle: "extraction", permission: "extraction.utiliser" },
    { chemin: "/analytique/comptes-odbc", libelle: "comptesOdbc", permission: "extraction.odbc.gerer" }] },
  { cle: "configuration", liens: [{ chemin: "/administration/catalogues", libelle: "catalogues", permission: "referentiel.lire" },
    { chemin: "/administration/types-identifiant", libelle: "typesIdentifiant", permission: "referentiel.lire" },
    { chemin: "/administration/patients", libelle: "parametresPatients", permission: "patient.lire" }, { chemin: "/administration/precautions", libelle: "precautions", permission: "precaution.lire" },
    { chemin: "/administration/alertes", libelle: "parametresAlertes", permission: "alerte.lire" }, { chemin: "/administration/eclosions", libelle: "parametresEclosions", permission: "eclosion.lire" },
    { chemin: "/administration/expositions", libelle: "parametresExpositions", permission: "exposition.lire" }, { chemin: "/administration/indicateurs", libelle: "indicateurs", permission: "analytique.lire" },
    { chemin: "/administration/calendrier-financier", libelle: "calendrierFinancier", permission: "analytique.administrer" },
    { chemin: "/administration/formulaires", libelle: "formulaires", permission: "configuration.administrer" },
    { chemin: "/administration/aides", libelle: "aidesTenant", permission: "configuration.administrer" }] },
  { cle: "administration", liens: [{ chemin: "/administration/acces", libelle: "acces", permission: "identite.lire" },
    { chemin: "/administration/installations", libelle: "installations", permission: "organisation.lire" }, { chemin: "/administration/journal", libelle: "journal", permission: "audit.configuration.lire" },
    { chemin: "/administration/tableau-de-bord", libelle: "tableauDeBordTenant", permission: "configuration.administrer" },
    { chemin: "/administration/notifications", libelle: "notifications", permission: "notification.administrer" },
    { chemin: "/administration/alertes-complication", libelle: "alertesComplication", permission: "evenement.administrer" },
    { chemin: "/administration/retention", libelle: "retention", permission: "retention.administrer" },
    { chemin: "/administration/archives", libelle: "archives", permission: "retention.archives.lire" },
    { chemin: "/administration/portabilite", libelle: "portabilite", permission: "portabilite.exporter" },
    { chemin: "/administration/preuves", libelle: "preuves", permission: "audit.consultations.lire" },
    { chemin: "/administration/securite", libelle: "securite", permission: "securite.evenements.gerer" }] },
];

/** Indicateurs du code (MT-06 a, règle 3) : le tenant en choisit et en ordonne, les permissions de l'utilisateur filtrent. */
const INDICATEURS = {
  CAS_SUIVIS: <IndicateurCasSuivis />, ALERTES_A_TRAITER: <IndicateurAlertesATraiter />, ALERTES_EMISES: <IndicateurAlertesEmises />,
  ECLOSIONS_OUVERTES: <IndicateurEclosionsOuvertes />, SIGNAUX: <IndicateurSignaux />, EXCEPTIONS: <IndicateurExceptions />,
  CONNECTEURS_ACTIFS: <IndicateurConnecteursActifs />,
};

/** Repères d'une route pour le fil d'Ariane : groupe de navigation, libellé de la vue, clé d'aide si elle diffère de la vue (MT-11, H-1). */
interface Reperes {
  readonly groupe: string;
  readonly vue: string;
  readonly aide?: string;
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
/**
 * Seuls les liens permis à l'utilisateur (MT-06 a, règle 2) ; un groupe sans lien permis disparaît. Un opérateur de la plateforme
 * ne voit que la console (MT-01 bis, règle 1).
 */
function groupesPermis(permissions: ReadonlySet<string> | null, estPlateforme: boolean): readonly GroupeNavigation[] {
  const estPermis = (permission: string | undefined) => (estPlateforme
    ? permission?.startsWith("plateforme.") === true && permissions?.has(permission) === true
    : permission === undefined || permissions?.has(permission) === true);
  return GROUPES.map((groupe) => ({ ...groupe, liens: groupe.liens.filter((lien) => estPermis(lien.permission)) }))
    .filter((groupe) => groupe.liens.length > 0);
}

/** Accueil selon la portée : tableau de bord du tenant, ou console pour un opérateur de la plateforme (MT-01 bis, CA-1). */
function Accueil() {
  if (useEstOperateurPlateforme()) return <Navigate to="/plateforme" replace />;
  return <PageTableauDeBord indicateurs={<IndicateursConfigures catalogue={INDICATEURS} />} />;
}

function Gabarit() {
  const { t } = useTranslation();
  const menu = useMenuPrincipal();
  const permissions = usePermissions();
  const estPlateforme = useEstOperateurPlateforme();
  const contenu = useRef<HTMLDivElement>(null);
  useTableauxDefilables(contenu);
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
        <IndicateurAvis />
        <BoutonTheme />
        {!estPlateforme && <BoutonSignalement />}
        <AideEcranCourant />
        <BoutonDeconnexion />
      </header>
      <RenouvellementSession />
      <BandeauArret />
      <div className={menu.estOuvert ? "cadre" : "cadre cadre-replie"}>
        {menu.estOuvert && <NavigationPrincipale id="navigation-principale" groupes={groupesPermis(permissions, estPlateforme)} onNaviguer={menu.apresNavigation} />}
        <div className="contenu" id="contenu" tabIndex={-1} ref={contenu}>
          <FilAriane />
          <Outlet />
        </div>
      </div>
    </>
  );
}

/** Section « Décès » de la fiche (ST-22) : déclaration et retrait proposés selon la permission `mortalite.declarer`. */
function SectionDeces() {
  return <PageDecesPatient peutDeclarer={usePermissions()?.has("mortalite.declarer") === true} />;
}

const reperes = (groupe: string, vue: string, aide?: string): Reperes => (aide === undefined ? { groupe, vue } : { groupe, vue, aide });

/** Aide de l'écran courant (MT-11, règle 1) : la clé vient des repères de la route affichée. */
function AideEcranCourant() {
  const courants = useMatches().map((correspondance) => correspondance.handle).filter(estReperes).at(-1);
  return courants === undefined ? null : <BoutonAide key={cleAide(courants)} cle={cleAide(courants)} />;
}

/** Clés d'aide de toutes les routes de l'application, dans l'ordre des routes (aide de la page d'aide et des compléments). */
function clesDesRoutes(): readonly string[] {
  return [...new Set(routes.flatMap((route) => [route, ...(route.children ?? [])]).map((route) => route.handle as unknown)
    .filter((handle): handle is Reperes => handle !== undefined && handle !== null).map(cleAide))];
}

/** Compléments du tenant : toutes les clés d'aide des routes (écran connu ou orphelin, règle 5), lues au rendu. */
function AidesDeLOrganisation() {
  return <PageAidesTenant cles={clesDesRoutes()} />;
}

/** Page « Aide » : seuls les écrans dont le lien de menu est permis (même filtre que la navigation, MT-11 règle 7). */
function AideDesEcransPermis() {
  const permissions = usePermissions();
  const estPlateforme = useEstOperateurPlateforme();
  const parChemin = new Map(routes.flatMap((route) => route.children ?? []).filter((route) => route.path !== undefined && route.handle !== undefined)
    .map((route) => [route.path, cleAide(route.handle as Reperes)]));
  const cles = groupesPermis(permissions, estPlateforme).flatMap((groupe) => groupe.liens)
    .map((lien) => parChemin.get(lien.chemin)).filter((cle): cle is string => cle !== undefined);
  return <PageAide cles={[...new Set(cles)]} />;
}

export const routes: RouteObject[] = [
  { path: "/connexion", element: <PageConnexion />, errorElement: <PageErreurInattendue /> },
  { path: "/connexion/organisation", element: <PageRetourOrganisation />, errorElement: <PageErreurInattendue /> },
  {
    element: <GardeSession><Gabarit /></GardeSession>,
    errorElement: <PageErreurInattendue />,
    children: [
      { path: "/", element: <Accueil />, handle: reperes("ensemble", "tableauDeBord") },
      { path: "/patients", element: <PageRecherchePatients />, handle: reperes("patients", "patients") },
      { path: "/patients/:id", element: <PageFichePatient complements={<><SectionParcours /><PagePrecautionsPatient /><PagePortagesPatient /><PageExpositionsPatient /><SectionDeces /><PageEvenementsPatient /><PageCasPatient /></>} />, handle: reperes("patients", "patients", "patientsFiche") },
      { path: "/patients/:id/contacts", element: <PageContactsPatient />, handle: reperes("patients", "patients", "patientsContacts") },
      { path: "/surveillance/cas", element: <PageRegistreCas />, handle: reperes("surveillance", "cas") },
      { path: "/surveillance/declarations-a-saisir", element: <PageDeclarationsASaisir />, handle: reperes("surveillance", "declarationsASaisir") },
      { path: "/parcours/sejours", element: <PageSejours />, handle: reperes("patients", "sejours") },
      { path: "/parcours/readmissions", element: <PageReadmissions />, handle: reperes("patients", "readmissions") },
      { path: "/parcours/rendez-vous-attendus", element: <PageRendezVousAttendus />, handle: reperes("patients", "rendezVousAttendus") },
      { path: "/alertes", element: <PageAlertes />, handle: reperes("patients", "alertes") },
      { path: "/administration/patients", element: <PageParametresPatient />, handle: reperes("configuration", "parametresPatients") },
      { path: "/administration/alertes", element: <PageParametresAlerte />, handle: reperes("configuration", "parametresAlertes") },
      { path: "/eclosions", element: <PageEclosions />, handle: reperes("eclosions", "eclosions") },
      { path: "/eclosions/:id", element: <PageEclosion />, handle: reperes("eclosions", "eclosions", "eclosion") },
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
      { path: "/analytique/evenements", element: <PageRapportEvenements />, handle: reperes("analytique", "rapportEvenements") },
      { path: "/analytique/mortalite", element: <PageRapportMortalite />, handle: reperes("analytique", "rapportMortalite") },
      { path: "/analytique/extraction", element: <PageClesExtraction />, handle: reperes("analytique", "extraction") },
      { path: "/analytique/comptes-odbc", element: <PageComptesOdbc />, handle: reperes("analytique", "comptesOdbc") },
      { path: "/administration/indicateurs", element: <PageIndicateurs />, handle: reperes("configuration", "indicateurs") },
      { path: "/administration/calendrier-financier", element: <PageCalendrierFinancier />, handle: reperes("configuration", "calendrierFinancier") },
      { path: "/administration/journal", element: <PageJournal />, handle: reperes("administration", "journal") },
      { path: "/administration/formulaires", element: <PageFormulaires />, handle: reperes("configuration", "formulaires") },
      { path: "/administration/tableau-de-bord", element: <PageParametresTableauDeBord />, handle: reperes("administration", "tableauDeBordTenant") },
      { path: "/administration/notifications", element: <PageNotifications />, handle: reperes("administration", "notifications") },
      { path: "/administration/alertes-complication", element: <PageAlertesComplication />, handle: reperes("administration", "alertesComplication") },
      { path: "/administration/retention", element: <PageRetention />, handle: reperes("administration", "retention") },
      { path: "/administration/archives", element: <PageArchives />, handle: reperes("administration", "archives") },
      { path: "/administration/transmissions", element: <PageTransmissions />, handle: reperes("interoperabilite", "transmissions") },
      { path: "/administration/migration", element: <PageMigration />, handle: reperes("interoperabilite", "migration") },
      { path: "/administration/reprise", element: <PageReprise />, handle: reperes("interoperabilite", "reprise") },
      { path: "/administration/portabilite", element: <PagePortabilite />, handle: reperes("administration", "portabilite") },
      { path: "/administration/preuves", element: <PagePreuves />, handle: reperes("administration", "preuves") },
      { path: "/administration/securite", element: <PageSecurite />, handle: reperes("administration", "securite") },
      { path: "/administration/securite/:id", element: <PageEvenementSecurite />, handle: reperes("administration", "securite", "evenementSecurite") },
      { path: "/plateforme", element: <PageVueEnsemble />, handle: reperes("plateforme", "vueEnsemble") },
      { path: "/plateforme/locataires", element: <PageLocataires />, handle: reperes("plateforme", "locataires") },
      { path: "/plateforme/modules", element: <PageModules />, handle: reperes("plateforme", "modulesPlateforme") },
      { path: "/plateforme/locataires/:id", element: <PageLocataire />, handle: reperes("plateforme", "locataires", "locataire") },
      { path: "/plateforme/offres", element: <PageOffres />, handle: reperes("plateforme", "offres") },
      { path: "/plateforme/facturation", element: <PageFacturation />, handle: reperes("plateforme", "facturation") },
      { path: "/plateforme/arrets", element: <PageArrets />, handle: reperes("plateforme", "arrets") },
      { path: "/plateforme/billets", element: <PageBilletsPlateforme />, handle: reperes("plateforme", "billetsSoutien") },
      { path: "/plateforme/billets/:id", element: <PageBilletPlateforme />, handle: reperes("plateforme", "billetsSoutien", "billetSoutien") },
      { path: "/soutien/billets", element: <PageMesBillets />, handle: reperes("ensemble", "mesBillets") },
      { path: "/soutien/billets/:id", element: <PageMonBillet />, handle: reperes("ensemble", "mesBillets", "monBillet") },
      { path: "/aide", element: <AideDesEcransPermis />, handle: reperes("ensemble", "aide") },
      { path: "/avis", element: <PageAvis />, handle: reperes("ensemble", "avis") },
      { path: "/mon-espace", element: <PageMonEspace />, handle: reperes("ensemble", "monEspace") },
      { path: "/administration/aides", element: <AidesDeLOrganisation />, handle: reperes("configuration", "aidesTenant") },
      { path: "*", element: <PageIntrouvable /> },
    ],
  },
];
