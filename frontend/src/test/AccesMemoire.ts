import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";
import type { AccesGateway } from "../identite/application/port/AccesGateway";
import type {
  Attribution, InstallationPortee, NouveauRole, NouvelleAttribution, NouvelUtilisateur, PageUtilisateurs, Role, Utilisateur,
} from "../identite/domaine/modele/Acces";

const PERMISSIONS = ["organisation.lire", "patient.identifiant.demasquer", "patient.lire"];

/** Doublure en mémoire : mêmes refus que l'API (400 par champ, 409, 404). */
export class AccesMemoire implements AccesGateway {
  readonly roles: Role[];
  readonly utilisateurs: Utilisateur[];
  readonly attributions = new Map<string, Attribution[]>();
  private compteur = 0;

  constructor(roles: readonly Role[] = [], utilisateurs: readonly Utilisateur[] = [],
    private readonly installations: readonly InstallationPortee[] = []) {
    this.roles = [...roles];
    this.utilisateurs = [...utilisateurs];
  }

  listerPermissions(): Promise<readonly string[]> {
    return Promise.resolve(PERMISSIONS);
  }

  listerRoles(): Promise<readonly Role[]> {
    return Promise.resolve([...this.roles]);
  }

  creerRole(nouveau: NouveauRole): Promise<string> {
    return this.executer(() => {
      const erreurs = [
        ...(/^[a-z0-9][a-z0-9-]{1,39}$/.test(nouveau.code) ? [] : [{ champ: "code", code: "identite.role.code-invalide" }]),
        ...(nouveau.permissions.length > 0 ? [] : [{ champ: "permissions", code: "identite.role.permissions-invalides" }]),
      ];
      if (erreurs.length > 0) throw new ErreurApi(400, "commun.validation.invalide", erreurs);
      if (this.roles.some((role) => role.code === nouveau.code)) throw new ErreurApi(409, "identite.role.code-deja-utilise");
      const id = this.nouvelId();
      this.roles.push({ id, code: nouveau.code, nom: nouveau.nom, permissions: [...nouveau.permissions].sort() });
      return id;
    });
  }

  listerUtilisateurs(page: number): Promise<PageUtilisateurs> {
    return Promise.resolve({ elements: this.utilisateurs.slice((page - 1) * 2, page * 2), page,
      totalPages: Math.ceil(this.utilisateurs.length / 2) });
  }

  inscrireUtilisateur(nouvel: NouvelUtilisateur): Promise<string> {
    return this.executer(() => {
      if (nouvel.sujet === "") {
        throw new ErreurApi(400, "commun.validation.invalide", [{ champ: "sujet", code: "identite.utilisateur.sujet-invalide" }]);
      }
      const id = this.nouvelId();
      this.utilisateurs.push({ id, sujet: nouvel.sujet, nomAffiche: nouvel.nomAffiche, estActif: true });
      return id;
    });
  }

  changerEtat(id: string, actif: boolean): Promise<void> {
    return this.executer(() => {
      const rang = this.utilisateurs.findIndex((utilisateur) => utilisateur.id === id);
      const trouve = this.utilisateurs[rang];
      if (trouve === undefined) throw new ErreurApi(404, "identite.utilisateur.introuvable");
      this.utilisateurs[rang] = { ...trouve, estActif: actif };
    });
  }

  listerAttributions(utilisateur: string): Promise<readonly Attribution[]> {
    return Promise.resolve([...(this.attributions.get(utilisateur) ?? [])]);
  }

  attribuer(utilisateur: string, nouvelle: NouvelleAttribution): Promise<string> {
    return this.executer(() => {
      const role = this.roles.find((candidat) => candidat.id === nouvelle.roleId);
      if (role === undefined) {
        throw new ErreurApi(400, "commun.validation.invalide", [{ champ: "roleId", code: "identite.attribution.role-requis" }]);
      }
      const id = this.nouvelId();
      this.attributions.set(utilisateur, [...(this.attributions.get(utilisateur) ?? []),
        { id, roleId: role.id, codeRole: role.code, installationId: nouvelle.installationId === "" ? null : nouvelle.installationId }]);
      return id;
    });
  }

  retirerAttribution(utilisateur: string, attribution: string): Promise<void> {
    this.attributions.set(utilisateur, (this.attributions.get(utilisateur) ?? []).filter((existante) => existante.id !== attribution));
    return Promise.resolve();
  }

  listerInstallations(): Promise<readonly InstallationPortee[]> {
    return Promise.resolve(this.installations);
  }

  private nouvelId(): string {
    this.compteur += 1;
    return `id-${String(this.compteur)}`;
  }

  private executer<T>(action: () => T): Promise<T> {
    try {
      return Promise.resolve(action());
    } catch (erreur) {
      return Promise.reject(erreur instanceof Error ? erreur : new Error(String(erreur)));
    }
  }
}
