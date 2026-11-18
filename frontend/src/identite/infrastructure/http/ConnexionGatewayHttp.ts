import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { ConnexionGateway } from "../../application/port/ConnexionGateway";
import type { ProfilConnexion } from "../../domaine/modele/Connexion";

const RACINE = "/api/v1/developpement";

export class ConnexionGatewayHttp implements ConnexionGateway {
  constructor(private readonly http: ClientHttp) {}

  profils(): Promise<readonly ProfilConnexion[]> {
    return this.http.lire<readonly ProfilConnexion[]>(`${RACINE}/profils`);
  }

  async ouvrir(profil: string): Promise<string> {
    return (await this.http.envoyer<{ readonly jeton: string }>(`${RACINE}/sessions`, { profil })).jeton;
  }
}
