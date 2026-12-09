import type { FournisseurIdentite } from "../identite/application/port/FournisseurIdentite";
import type { CibleConnexion } from "../identite/domaine/modele/Connexion";

/** Doublure du fournisseur d'identité (ST-14) : disponibilité, échange et renouvellement programmables. */
export class FournisseurIdentiteMemoire implements FournisseurIdentite {
  disponible = false;
  jetonEchange = "";
  retour = "/";
  echangeRefuse = false;
  jetonRenouvele: string | null = null;
  delaiInactivite: number | null = null;
  readonly demandes: string[] = [];
  readonly cibles: (CibleConnexion | undefined)[] = [];
  /** Chemins de retour demandés à chaque déconnexion. */
  readonly deconnexions: string[] = [];
  /** Le fournisseur ne répond pas : sa configuration publique est illisible. */
  estAdresseRefusee = false;
  /** Organisation désignée par le sous-domaine (ST-64). */
  organisationAdresse: string | null = null;
  /** Le fournisseur par défaut est celui de la console de l'éditeur (ST-64). */
  consoleParDefaut = false;

  estDisponible(): Promise<boolean> {
    return Promise.resolve(this.disponible);
  }

  adresseConnexion(retour: string, organisation?: CibleConnexion): Promise<string> {
    this.demandes.push(retour);
    this.cibles.push(organisation);
    if (this.estAdresseRefusee) return Promise.reject(new Error("fournisseur injoignable"));
    return Promise.resolve(`/oidc/connexion?retour=${encodeURIComponent(retour)}`);
  }

  echanger(code: string, etat: string): Promise<{ readonly jeton: string; readonly retour: string }> {
    if (this.echangeRefuse || code === "" || etat === "") return Promise.reject(new Error("refus"));
    return Promise.resolve({ jeton: this.jetonEchange, retour: this.retour });
  }

  renouveler(): Promise<string | null> {
    return Promise.resolve(this.jetonRenouvele);
  }

  inactivite(): number | null {
    return this.delaiInactivite;
  }

  organisationDeLAdresse(): string | null {
    return this.organisationAdresse;
  }

  estConsoleParDefaut(): boolean {
    return this.consoleParDefaut;
  }

  deconnecter(retour: string): Promise<void> {
    this.deconnexions.push(retour);
    this.delaiInactivite = null;
    return Promise.resolve();
  }
}
