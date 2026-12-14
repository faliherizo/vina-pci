import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { TransmissionGateway } from "../../application/port/TransmissionGateway";
import type { Designation, FiltreFile, PageTransmissions, ReferentielDesignation } from "../../domaine/modele/Transmission";

const RACINE = "/api/v1/transmissions";
const TAILLE = 20;

export class TransmissionGatewayHttp implements TransmissionGateway {
  constructor(private readonly http: ClientHttp) {}

  /** Les valeurs désignables sont celles des catalogues désignés en surveillance ; seules les deux listes utiles sont retenues. */
  async lireReferentiel(): Promise<ReferentielDesignation> {
    const parametres = await this.http.lire<{ readonly valeurs: ReferentielDesignation }>("/api/v1/surveillance/parametres");
    return { etats: parametres.valeurs.etats, programmes: parametres.valeurs.programmes };
  }

  lireDesignation(): Promise<Designation> {
    return this.http.lire<Designation>(`${RACINE}/designation`);
  }

  async definirDesignation(designation: Designation): Promise<void> {
    await this.http.envoyer<unknown>(`${RACINE}/designation`, designation);
  }

  listerTransmissions(page: number, filtre: FiltreFile = {}): Promise<PageTransmissions> {
    const statut = filtre.statut === undefined ? "" : `&statut=${filtre.statut}`;
    const destination = filtre.destination === undefined ? "" : `&destination=${filtre.destination}`;
    return this.http.lire<PageTransmissions>(`${RACINE}?page=${String(page)}&taille=${String(TAILLE)}${statut}${destination}`);
  }

  async saisir(transmission: string): Promise<void> {
    await this.http.envoyer<unknown>(`${RACINE}/${encodeURIComponent(transmission)}/saisie`);
  }
}
