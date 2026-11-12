import { ErreurApi } from "../commun/domaine/erreur/ErreursApi";
import type { IntegrationGateway } from "../integration/application/port/IntegrationGateway";
import type {
  Connecteur, InstallationEmettrice, MessageEnException, NouveauConnecteur, PageExceptions,
} from "../integration/domaine/modele/Integration";

/** Doublure en mémoire : mêmes refus que l'API (400 par champ, 409) ; exceptions paginées par deux. */
export class IntegrationMemoire implements IntegrationGateway {
  private connecteurs: Connecteur[];
  private compteur = 0;

  constructor(connecteurs: readonly Connecteur[] = [], private readonly exceptions: readonly MessageEnException[] = [],
    private readonly installations: readonly InstallationEmettrice[] = [], private readonly types: readonly string[] = []) {
    this.connecteurs = [...connecteurs];
  }

  listerConnecteurs(): Promise<readonly Connecteur[]> {
    return Promise.resolve([...this.connecteurs]);
  }

  creerConnecteur(nouveau: NouveauConnecteur): Promise<string> {
    const erreurs = [
      ...(/^[A-Z0-9][A-Z0-9_-]{0,29}$/.test(nouveau.code) ? [] : [{ champ: "code", code: "integration.connecteur.code-invalide" }]),
      ...(nouveau.installationId === "" ? [{ champ: "installationId", code: "integration.connecteur.installation-inconnue" }] : []),
    ];
    if (erreurs.length > 0) return Promise.reject(new ErreurApi(400, "commun.validation.invalide", erreurs));
    if (this.connecteurs.some((connecteur) => connecteur.code === nouveau.code)) {
      return Promise.reject(new ErreurApi(409, "integration.connecteur.code-deja-utilise"));
    }
    this.compteur += 1;
    const id = `c-${String(this.compteur)}`;
    this.connecteurs.push({ id, code: nouveau.code, nom: nouveau.nom, systemeSource: nouveau.systemeSource,
      installationId: nouveau.installationId, typeDossier: nouveau.typeDossier,
      typeProvincial: nouveau.typeProvincial === "" ? null : nouveau.typeProvincial, estActif: true });
    return Promise.resolve(id);
  }

  changerEtat(id: string, actif: boolean): Promise<void> {
    this.connecteurs = this.connecteurs.map((connecteur) => (connecteur.id === id ? { ...connecteur, estActif: actif } : connecteur));
    return Promise.resolve();
  }

  listerExceptions(page: number): Promise<PageExceptions> {
    return Promise.resolve({ elements: this.exceptions.slice((page - 1) * 2, page * 2), page,
      totalPages: Math.ceil(this.exceptions.length / 2), total: this.exceptions.length });
  }

  listerInstallations(): Promise<readonly InstallationEmettrice[]> {
    return Promise.resolve(this.installations);
  }

  listerTypesIdentifiant(): Promise<readonly string[]> {
    return Promise.resolve(this.types);
  }
}
