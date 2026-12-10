import type { Billet, NouveauBillet, PageBillets } from "../../domaine/modele/Billet";

/** Billets du demandeur, en portée du tenant (ST-68, CA-1 et CA-3) : le serveur ne rend que ceux de l'utilisateur de la session. */
export interface SoutienGateway {
  /** Rend l'identifiant du billet créé. */
  signaler(nouveau: NouveauBillet): Promise<string>;
  mesBillets(page: number): Promise<PageBillets>;
  monBillet(id: string): Promise<Billet>;
  repondreAuSoutien(id: string, texte: string): Promise<void>;
  /** Adresse `data:` de la capture jointe au billet. */
  maCapture(id: string): Promise<string>;
}
