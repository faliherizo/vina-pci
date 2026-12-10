import { useTranslation } from "react-i18next";
import { IconeConnexion, type FormeIcone } from "./IconeConnexion";

const ATOUTS: readonly FormeIcone[] = ["surveillance", "alertes", "securite", "isolation"];

/**
 * Atouts de la plateforme et mention de l'éditeur (ST-66). Sous le panneau de marque dès 1024 px ; sous la carte de connexion en
 * deçà, pour que les commandes viennent d'abord sur un téléphone. Contenu identique à toute largeur (1.4.10 : rien n'est retiré).
 */
export function AtoutsPlateforme() {
  const { t } = useTranslation();
  return (
    <footer className="connexion-atouts">
      <p id="titre-atouts" className="connexion-atouts-titre">{t("connexion.marque.atouts")}</p>
      <ul aria-labelledby="titre-atouts">
        {ATOUTS.map((atout) => (
          <li key={atout}>
            <IconeConnexion forme={atout} />
            <span>{t(`connexion.marque.${atout}`)}</span>
          </li>
        ))}
      </ul>
      <p className="connexion-editeur">{t("connexion.marque.editeur")}</p>
    </footer>
  );
}
