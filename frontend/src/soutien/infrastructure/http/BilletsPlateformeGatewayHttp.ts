import type { ClientHttp } from "../../../commun/application/port/ClientHttp";
import type { BilletsPlateformeGateway } from "../../application/port/BilletsPlateformeGateway";
import type { Billet, FiltresBillets, PageBillets, Priorite, ReponseEditeur, StatutFinal, SyntheseBillets } from "../../domaine/modele/Billet";
import { versAdresseDonnees } from "../navigateur/LectureImageNavigateur";

const BILLETS = "/api/v1/plateforme/billets";
const TAILLE = 20;

const chemin = (id: string) => `${BILLETS}/${encodeURIComponent(id)}`;

/** Paramètres de la file : un filtre absent n'est pas transmis. */
function requete(filtres: FiltresBillets, page: number): string {
  const parametres = new URLSearchParams();
  if (filtres.priorite !== null) parametres.set("priorite", filtres.priorite);
  if (filtres.statut !== null) parametres.set("statut", filtres.statut);
  if (filtres.ouverts) parametres.set("ouverts", "true");
  parametres.set("page", String(page));
  parametres.set("taille", String(TAILLE));
  return parametres.toString();
}

export class BilletsPlateformeGatewayHttp implements BilletsPlateformeGateway {
  constructor(private readonly http: ClientHttp) {}

  file(filtres: FiltresBillets, page: number): Promise<PageBillets> {
    return this.http.lire<PageBillets>(`${BILLETS}?${requete(filtres, page)}`);
  }

  synthese(): Promise<SyntheseBillets> {
    return this.http.lire<SyntheseBillets>(`${BILLETS}/synthese`);
  }

  billet(id: string): Promise<Billet> {
    return this.http.lire<Billet>(chemin(id));
  }

  async capture(id: string): Promise<string> {
    return versAdresseDonnees((await this.http.telecharger(`${chemin(id)}/capture`)).contenu);
  }

  async repondreAuDemandeur(id: string, reponse: ReponseEditeur): Promise<void> {
    await this.http.envoyer<unknown>(`${chemin(id)}/messages`, reponse);
  }

  async reclasser(id: string, priorite: Priorite): Promise<void> {
    await this.http.envoyer<unknown>(`${chemin(id)}/priorite`, { priorite });
  }

  async changerStatut(id: string, statut: StatutFinal): Promise<void> {
    await this.http.envoyer<unknown>(`${chemin(id)}/statut`, { statut });
  }
}
