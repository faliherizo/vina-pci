import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { createBrowserRouter, RouterProvider } from "react-router";
import { AuthentificationDeveloppement } from "../../commun/infrastructure/authentification/AuthentificationDeveloppement";
import { creerI18n } from "../../commun/i18n/configuration/creerI18n";
import { creerDependances } from "../composition/creerDependances";
import { routes } from "../routes/routes";
import { Application } from "./Application";
import "./styles.css";

const i18n = creerI18n(navigator.language === "en-CA" ? "en-CA" : "fr-CA");
const jetonDeveloppement: unknown = import.meta.env["VITE_JETON_DEVELOPPEMENT"];
/** Développement seulement (MT-01 bis, règle 6) : un jeton substitué dans l'onglet, ex. de plateforme pour la console. */
const jetonSubstitue = sessionStorage.getItem("pci.jeton-developpement");
const session = new AuthentificationDeveloppement(jetonSubstitue ?? (typeof jetonDeveloppement === "string" ? jetonDeveloppement : ""));
const racine = document.getElementById("racine");
if (racine !== null) {
  createRoot(racine).render(
    <StrictMode>
      <Application dependances={creerDependances(session, () => i18n.language)} i18n={i18n}>
        <RouterProvider router={createBrowserRouter(routes)} />
      </Application>
    </StrictMode>,
  );
}
