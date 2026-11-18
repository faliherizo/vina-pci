import type { ConnexionGateway } from "../identite/application/port/ConnexionGateway";
import type { ProfilConnexion } from "../identite/domaine/modele/Connexion";
import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";

/** Jeton lisible par la session de l'onglet, valide une heure ; le sujet distingue les profils. */
export function jetonDeTest(revendications: object): string {
  const charge = btoa(JSON.stringify({ exp: Math.floor(Date.now() / 1000) + 3600, ...revendications })).replace(/\+/g, "-")
    .replace(/\//g, "_").replace(/=+$/, "");
  return `entete.${charge}.signature`;
}

/** Doublure de la connexion de démonstration : profils fixés par le test, refus comme l'API hors profil local. */
export class ConnexionMemoire implements ConnexionGateway {
  profilsProposes: ProfilConnexion[] = [];
  /** Simule une API sans émetteur de démonstration (profils et sessions refusés). */
  estSansDemonstration = false;

  profils(): Promise<readonly ProfilConnexion[]> {
    if (this.estSansDemonstration) return Promise.reject(new ErreurApi(401, "commun.securite.non-authentifie", []));
    return Promise.resolve(this.profilsProposes);
  }

  ouvrir(profil: string): Promise<string> {
    const choisi = this.profilsProposes.find((propose) => propose.code === profil);
    if (choisi === undefined) return Promise.reject(new ErreurApi(404, "identite.demonstration.profil-inconnu", []));
    return Promise.resolve(jetonDeTest(choisi.portee === "plateforme"
      ? { sub: profil, portee: "plateforme", permissions: ["plateforme.locataires.lire"] } : { sub: profil, locataire: "tenant-a" }));
  }
}
