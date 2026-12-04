import type { AvisGateway } from "../notification/application/port/AvisGateway";
import type { Avis, PageAvis } from "../notification/domaine/modele/Avis";
import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";

/** Doublure des avis (ST-32) : avis fixés par le test ; lire un avis inconnu donne le même refus que l'API. */
export class AvisMemoire implements AvisGateway {
  constructor(public avis: Avis[] = []) {}

  lister(page: number): Promise<PageAvis> {
    return Promise.resolve({ elements: this.avis.slice((page - 1) * 20, page * 20), page,
      totalPages: Math.ceil(this.avis.length / 20), total: this.avis.length });
  }

  nonLus(): Promise<number> {
    return Promise.resolve(this.avis.filter((avis) => !avis.lu).length);
  }

  lire(id: string): Promise<void> {
    if (!this.avis.some((avis) => avis.id === id)) {
      return Promise.reject(new ErreurApi(404, "notification.avis.introuvable", []));
    }
    this.avis = this.avis.map((avis) => (avis.id === id ? { ...avis, lu: true } : avis));
    return Promise.resolve();
  }

  toutLire(): Promise<void> {
    this.avis = this.avis.map((avis) => ({ ...avis, lu: true }));
    return Promise.resolve();
  }
}
