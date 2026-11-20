import type { FournisseurIdentite } from "../identite/application/port/FournisseurIdentite";

/** Doublure du fournisseur d'identité (ST-14) : disponibilité, échange et renouvellement programmables. */
export class FournisseurIdentiteMemoire implements FournisseurIdentite {
  disponible = false;
  jetonEchange = "";
  retour = "/";
  echangeRefuse = false;
  jetonRenouvele: string | null = null;
  delaiInactivite: number | null = null;
  readonly demandes: string[] = [];
  oublis = 0;

  estDisponible(): Promise<boolean> {
    return Promise.resolve(this.disponible);
  }

  adresseConnexion(retour: string): Promise<string> {
    this.demandes.push(retour);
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

  oublier(): void {
    this.oublis += 1;
    this.delaiInactivite = null;
  }
}
