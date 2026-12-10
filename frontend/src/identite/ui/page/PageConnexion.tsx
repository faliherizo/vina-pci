import { useTranslation } from "react-i18next";
import { AtoutsPlateforme } from "../composant/AtoutsPlateforme";
import { ChoixOrganisation } from "../composant/ChoixOrganisation";
import { ConnexionOrganisation } from "../composant/ConnexionOrganisation";
import { IconeConnexion } from "../composant/IconeConnexion";
import { PresentationPlateforme } from "../composant/PresentationPlateforme";
import { ProfilsDemonstration } from "../composant/ProfilsDemonstration";
import { Navigate, useSearchParams } from "react-router";
import { useSessionObservee } from "../../../commun/application/cas-utilisation/useSession";
import { retourApresConnexion } from "../../../commun/domaine/regle/cheminConnexion";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useOrganisationConnexion, useOuvrirSession, useProfilsConnexion } from "../../application/cas-utilisation/useConnexion";
import { useCodeOrganisation } from "../../application/cas-utilisation/useCodeOrganisation";

/** Motifs de la fermeture précédente (MT-02 ter) et la clé de leur avis. Une Map : un motif forgé (« toString », « __proto__ »)
 * ne doit jamais atteindre une propriété héritée. */
const AVIS: ReadonlyMap<string, string> = new Map([["expiree", "connexion.expiree"], ["deconnexion", "connexion.deconnectee"]]);

/** Fournisseur de l'organisation du lien direct (MT-12 a), sinon celui de démonstration. */
function ConnexionParOrganisation({ code, retour }: { readonly code: string | null; readonly retour: string }) {
  const { t } = useTranslation();
  const organisation = useOrganisationConnexion(code);
  if (code === null) return <><ChoixOrganisation retour={retour} /><ConnexionOrganisation retour={retour} /></>;
  if (organisation.isError) return <AlerteErreur erreur={organisation.error} />;
  if (organisation.data === null) return <p role="alert">{t("connexion.organisation.introuvable")}</p>;
  return organisation.data === undefined ? null : <ConnexionOrganisation retour={retour} organisation={organisation.data} />;
}

/** Avis de la fermeture précédente : le texte porte le motif, l'icône et le liseré ne font que le signaler (1.4.1). */
function AvisFermeture({ motif }: { readonly motif: string | null }) {
  const { t } = useTranslation();
  const cle = motif === null ? undefined : AVIS.get(motif);
  if (cle === undefined) return null;
  return <p role="status" className="avis"><IconeConnexion forme="avis" /><span>{t(cle)}</span></p>;
}

/**
 * Connexion (MT-02 ter, UI-53, ST-66) : présentation de la plateforme, puis une carte qui porte le motif de la fermeture précédente,
 * le choix de l'organisation, la connexion par son fournisseur d'identité et les profils de démonstration (ADR 0018). Par le lien
 * direct d'une organisation (« ?organisation=code », MT-12 a), la connexion passe par le fournisseur d'identité que l'éditeur lui a
 * inscrit ; un code inconnu reçoit la même réponse qu'une organisation suspendue. Servie depuis le sous-domaine d'une organisation
 * (« code.domaine », ST-64), la page la choisit de même, sauf lien direct vers une autre. Une fois la session ouverte, retour à la
 * page demandée.
 */
export function PageConnexion() {
  const { t } = useTranslation();
  const [parametres] = useSearchParams();
  const session = useSessionObservee();
  const profils = useProfilsConnexion();
  const ouverture = useOuvrirSession();
  const organisation = useCodeOrganisation(parametres.get("organisation"));

  if (ouverture.isSuccess && session.estOuverte()) return <Navigate to={retourApresConnexion(parametres.get("retour"))} replace />;
  return (
    <div className="connexion-page">
      <PresentationPlateforme />
      <main className="connexion">
        <h1>{t("connexion.titre")}</h1>
        <p>{t("connexion.sousTitre")}</p>
        <AvisFermeture motif={parametres.get("motif")} />
        <ConnexionParOrganisation code={organisation} retour={parametres.get("retour") ?? "/"} />
        {profils.isPending && <p role="status">{t("commun.chargement")}</p>}
        {profils.isError && <p>{t("connexion.fournisseur")}</p>}
        {ouverture.isError && <AlerteErreur erreur={ouverture.error} />}
        {profils.data !== undefined && (
          <ProfilsDemonstration profils={profils.data} estEnCours={ouverture.isPending} choisir={(code) => { ouverture.mutate(code); }} />
        )}
      </main>
      <AtoutsPlateforme />
    </div>
  );
}
