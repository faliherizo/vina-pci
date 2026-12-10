import { useTranslation } from "react-i18next";
import { IconeConnexion } from "./IconeConnexion";

/**
 * En-tête de la page Connexion (ST-66) : nom du produit et proposition de valeur. Panneau de marque à gauche dès 1024 px, bandeau
 * compact au-dessus de la carte en deçà. Aucun titre : le seul `h1` de la page est « Connexion ».
 */
export function PresentationPlateforme() {
  const { t } = useTranslation();
  return (
    <header className="connexion-marque">
      <p className="connexion-produit">
        <IconeConnexion forme="plateforme" />
        <span>{t("connexion.marque.nom")}</span>
      </p>
      <p className="connexion-proposition">{t("connexion.marque.proposition")}</p>
    </header>
  );
}
