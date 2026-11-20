import { useState } from "react";
import { useTranslation } from "react-i18next";
import { useFournisseurIdentite } from "../../application/cas-utilisation/useFournisseurIdentite";
import { useDisponibiliteFournisseur } from "../../application/cas-utilisation/useConnexionOrganisation";

/**
 * Connexion par le compte de l'organisation (ST-14, ADR 0026) : redirige vers la page de connexion du fournisseur d'identité,
 * fédéré à l'annuaire Active Directory. Proposée seulement si le fournisseur répond.
 */
export function ConnexionOrganisation({ retour }: { readonly retour: string }) {
  const { t } = useTranslation();
  const fournisseur = useFournisseurIdentite();
  const disponible = useDisponibiliteFournisseur();
  const [estEnCours, setEstEnCours] = useState(false);
  if (disponible.data !== true) return null;
  const ouvrir = () => {
    setEstEnCours(true);
    void fournisseur.adresseConnexion(retour).then((adresse) => { window.location.assign(adresse); });
  };
  return (
    <section aria-labelledby="titre-organisation">
      <h2 id="titre-organisation">{t("connexion.organisation.titre")}</h2>
      <p>{t("connexion.organisation.explication")}</p>
      <button type="button" className="principal" disabled={estEnCours} onClick={ouvrir}>{t("connexion.organisation.bouton")}</button>
    </section>
  );
}
