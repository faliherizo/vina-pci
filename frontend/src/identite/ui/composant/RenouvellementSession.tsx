import { useEffect, useRef } from "react";
import { useSession } from "../../../commun/application/cas-utilisation/useSession";
import { useFournisseurIdentite } from "../../application/cas-utilisation/useFournisseurIdentite";
import { decisionRenouvellement, expirationJeton } from "../../domaine/regle/renouvellement";

/** Intervalle de contrôle de la session ouverte par le fournisseur d'identité. */
export const INTERVALLE_CONTROLE = 15_000;
const ACTIVITES = ["pointerdown", "keydown", "wheel", "touchstart"] as const;

/**
 * Fin de session par inactivité (B.8.3, ADR 0026) pour une session ouverte par le fournisseur d'identité : toute activité est notée ;
 * à l'approche de l'échéance du jeton, il est renouvelé s'il y a eu activité dans le délai de l'organisme, sinon la session est
 * fermée (« expirée »). Quitter les pages de l'application sur une session fermée (déconnexion, expiration) fait oublier le jeton de
 * renouvellement. Sans rendu visible ; sans effet sur une session de démonstration.
 */
export function RenouvellementSession({ maintenant = Date.now }: { readonly maintenant?: () => number }) {
  const session = useSession();
  const fournisseur = useFournisseurIdentite();
  const derniereActivite = useRef(maintenant());
  useEffect(() => {
    const noter = () => { derniereActivite.current = maintenant(); };
    ACTIVITES.forEach((activite) => { window.addEventListener(activite, noter, { passive: true }); });
    const controle = window.setInterval(() => {
      const inactivite = fournisseur.inactivite();
      if (inactivite === null) return;
      const decision = decisionRenouvellement({ maintenant: maintenant(), derniereActivite: derniereActivite.current, inactivite,
        expirationJeton: expirationJeton(session.jeton()) });
      if (decision === "fermer") {
        session.fermer("expiree");
      } else if (decision === "renouveler") {
        void fournisseur.renouveler().then((jeton) => { if (jeton !== null) session.ouvrir(jeton); });
      }
    }, INTERVALLE_CONTROLE);
    return () => {
      window.clearInterval(controle);
      ACTIVITES.forEach((activite) => { window.removeEventListener(activite, noter); });
      if (!session.estOuverte()) fournisseur.oublier();
    };
  }, [session, fournisseur, maintenant]);
  return null;
}
