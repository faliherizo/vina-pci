import { NavLink, Outlet, type RouteObject } from "react-router";
import { useTranslation } from "react-i18next";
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
          <NavLink to="/administration/types-identifiant">{t("application.typesIdentifiant")}</NavLink>{" "}
          <NavLink to="/administration/installations">{t("application.installations")}</NavLink>{" "}
          <NavLink to="/administration/catalogues">{t("application.catalogues")}</NavLink>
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
      { path: "/patients/:id", element: <PageFichePatient /> },
      { path: "/administration/types-identifiant", element: <PageTypesIdentifiant /> },
      { path: "/administration/installations", element: <PageInstallations /> },
      { path: "/administration/catalogues", element: <PageCatalogues /> },
    ],
  },
];
