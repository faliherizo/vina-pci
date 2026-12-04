import type { PageAvis } from "../../domaine/modele/Avis";

/** Avis dans l'application de l'utilisateur connecté (ST-32) ; chacun ne reçoit que les avis de ses permissions. */
export interface AvisGateway {
  lister(page: number): Promise<PageAvis>;
  nonLus(): Promise<number>;
  lire(avis: string): Promise<void>;
  toutLire(): Promise<void>;
}
