import { useTranslation } from "react-i18next";
import { Link } from "react-router";
import { useEstOperateurPlateforme } from "../../../commun/ui/composant/useEstOperateurPlateforme";
import { useAvisNonLus } from "../../application/cas-utilisation/useAvis";
import { compteurAffiche } from "../../domaine/modele/Avis";

/**
 * Accès aux avis dans l'en-tête (ST-32, UI-82) : lien vers la page des avis, nombre de non lus dans son nom accessible. Rien pour
 * la console de l'éditeur (aucun tenant).
 */
export function IndicateurAvis() {
  const { t } = useTranslation();
  const estTenant = !useEstOperateurPlateforme();
  const nonLus = useAvisNonLus(estTenant);
  if (!estTenant) return null;
  const nombre = nonLus.data ?? 0;
  return (
    <Link to="/avis" className="indicateur-avis" aria-label={t("avis.indicateur", { count: nombre })}>
      {t("avis.titre")}
      {nombre > 0 && <span className="pastille" aria-hidden="true">{compteurAffiche(nombre)}</span>}
    </Link>
  );
}
