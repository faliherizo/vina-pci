import { NavLink, Outlet, type RouteObject } from "react-router";
import { useTranslation } from "react-i18next";
import { PageAlertes } from "../../alerte/ui/page/PageAlertes";
import { PageParametresAlerte } from "../../alerte/ui/page/PageParametresAlerte";
import { PagePortagesPatient } from "../../alerte/ui/page/PagePortagesPatient";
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

/** Gabarit : en-tête dans le flux (aucun élément fixe qui recouvrirait le contenu), navigation principale. */
function Gabarit() {
  const { t } = useTranslation();
  return (
    <>
      <header>
        <p>{t("application.titre")}</p>
        <nav aria-label={t("application.navigation")}>
          <NavLink to="/patients">{t("application.patients")}</NavLink>{" "}
          <NavLink to="/surveillance/cas">{t("application.cas")}</NavLink>{" "}
          <NavLink to="/alertes">{t("application.alertes")}</NavLink>{" "}
          <NavLink to="/administration/types-identifiant">{t("application.typesIdentifiant")}</NavLink>{" "}
          <NavLink to="/administration/installations">{t("application.installations")}</NavLink>{" "}
          <NavLink to="/administration/catalogues">{t("application.catalogues")}</NavLink>{" "}
          <NavLink to="/administration/acces">{t("application.acces")}</NavLink>{" "}
          <NavLink to="/administration/integration">{t("application.integration")}</NavLink>{" "}
          <NavLink to="/administration/laboratoire">{t("application.laboratoire")}</NavLink>{" "}
          <NavLink to="/administration/precautions">{t("application.precautions")}</NavLink>{" "}
          <NavLink to="/administration/surveillance">{t("application.surveillance")}</NavLink>{" "}
          <NavLink to="/administration/alertes">{t("application.parametresAlertes")}</NavLink>
        </nav>
      </header>
      <Outlet />
    </>
  );
}

export const routes: RouteObject[] = [
  {
    element: <Gabarit />,
    children: [
      { path: "/", element: <PageRecherchePatients /> },
      { path: "/patients", element: <PageRecherchePatients /> },
      { path: "/patients/:id", element: <PageFichePatient complements={<><SectionParcours /><PagePrecautionsPatient /><PagePortagesPatient /><PageCasPatient /></>} /> },
      { path: "/surveillance/cas", element: <PageRegistreCas /> },
      { path: "/alertes", element: <PageAlertes /> },
      { path: "/administration/alertes", element: <PageParametresAlerte /> },
      { path: "/administration/types-identifiant", element: <PageTypesIdentifiant /> },
      { path: "/administration/installations", element: <PageInstallations /> },
      { path: "/administration/catalogues", element: <PageCatalogues /> },
      { path: "/administration/acces", element: <PageAcces /> },
      { path: "/administration/integration", element: <PageIntegration /> },
      { path: "/administration/laboratoire", element: <PageLaboratoire /> },
      { path: "/administration/precautions", element: <PagePrecautions /> },
      { path: "/administration/surveillance", element: <PageSurveillance /> },
    ],
  },
];
