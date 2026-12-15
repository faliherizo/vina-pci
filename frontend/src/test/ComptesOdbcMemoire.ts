import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";
import type { ComptesOdbcGateway } from "../extraction/application/port/ComptesOdbcGateway";
import type { CompteOdbc, CompteOdbcEmis, CompteOdbcRattache, ComptesOdbc, ModeCompteOdbc } from "../extraction/domaine/modele/CompteOdbc";

export const POINT_ACCES_ODBC = { hote: "bd.exemple.local", port: 5432, base: "pci", schema: "rapports" };

/**
 * Doublure des comptes ODBC (ST-74) : mêmes refus que l'API pour un libellé vide, un compte inconnu ou le plafond atteint ; identité
 * Entra hors motif ou déjà rattachée (ST-77).
 */
export class ComptesOdbcMemoire implements ComptesOdbcGateway {
  private motsDePasse = 0;

  constructor(public comptes: CompteOdbc[] = [], public plafond = 5, public modesOfferts: ModeCompteOdbc[] = ["MOT_DE_PASSE"]) {}

  lister(): Promise<ComptesOdbc> {
    return Promise.resolve({ comptes: this.comptes, pointAcces: POINT_ACCES_ODBC, plafond: this.plafond, modesOfferts: this.modesOfferts });
  }

  rattacher(identite: string, libelle: string): Promise<CompteOdbcRattache> {
    const champs = [
      ...(/^[A-Za-z0-9._-]+@[A-Za-z0-9_-]+(\.[A-Za-z0-9_-]+)+$/.test(identite) ? [] : [{ champ: "identite", code: "extraction.identite-entra-invalide" }]),
      ...(libelle === "" ? [{ champ: "libelle", code: "extraction.libelle-invalide" }] : []),
    ];
    if (champs.length > 0) return Promise.reject(new ErreurApi(400, "commun.validation.invalide", champs));
    if (this.comptes.some((compte) => compte.nom === identite)) {
      return Promise.reject(new ErreurApi(409, "extraction.identite-entra-deja-rattachee", []));
    }
    this.comptes = [...this.comptes, { nom: identite, libelle, creePar: "pilote-1", creeLe: "2026-12-14T14:00:00Z", renouveleLe: null,
      mode: "ENTRA" }];
    return Promise.resolve({ nom: identite });
  }

  creer(libelle: string): Promise<CompteOdbcEmis> {
    if (libelle === "") {
      return Promise.reject(new ErreurApi(400, "commun.validation.invalide", [{ champ: "libelle", code: "extraction.libelle-invalide" }]));
    }
    const nom = `odbc_${String(this.comptes.length + 1).padStart(16, "0")}`;
    this.comptes = [...this.comptes, { nom, libelle, creePar: "pilote-1", creeLe: "2026-12-14T14:00:00Z", renouveleLe: null,
      mode: "MOT_DE_PASSE" }];
    return Promise.resolve({ nom, motDePasse: this.motDePasse() });
  }

  renouveler(nom: string): Promise<CompteOdbcEmis> {
    if (!this.comptes.some((compte) => compte.nom === nom)) return Promise.reject(new ErreurApi(404, "extraction.compte-odbc-introuvable", []));
    this.comptes = this.comptes.map((compte) => (compte.nom === nom ? { ...compte, renouveleLe: "2026-12-15T09:00:00Z" } : compte));
    return Promise.resolve({ nom, motDePasse: this.motDePasse() });
  }

  revoquer(nom: string): Promise<void> {
    if (!this.comptes.some((compte) => compte.nom === nom)) return Promise.reject(new ErreurApi(404, "extraction.compte-odbc-introuvable", []));
    this.comptes = this.comptes.filter((compte) => compte.nom !== nom);
    return Promise.resolve();
  }

  private motDePasse(): string {
    this.motsDePasse += 1;
    return `Mot-de-passe-${String(this.motsDePasse)}`;
  }
}
