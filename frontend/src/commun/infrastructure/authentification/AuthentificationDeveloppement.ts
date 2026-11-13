import type { FournisseurJeton, PorteeSession } from "../../application/port/FournisseurJeton";

interface Revendications {
  readonly locataire?: string;
  readonly portee?: string;
  readonly permissions?: readonly string[];
}

/**
 * Session de DÉVELOPPEMENT : jeton HS256 produit par `backend/outils/jeton-dev.sh` et fourni par la variable
 * `VITE_JETON_DEVELOPPEMENT`. Remplacé en production par la connexion OIDC au fournisseur d'identité du tenant (MT-02).
 */
export class AuthentificationDeveloppement implements FournisseurJeton {
  constructor(private readonly jetonBrut: string) {}

  jeton(): string {
    return this.jetonBrut;
  }

  locataire(): string {
    return this.revendications().locataire ?? "";
  }

  portee(): PorteeSession {
    return this.revendications().portee === "plateforme" ? "plateforme" : "locataire";
  }

  permissionsPlateforme(): readonly string[] {
    return this.portee() === "plateforme" ? this.revendications().permissions ?? [] : [];
  }

  private revendications(): Revendications {
    const charge = this.jetonBrut.split(".")[1] ?? "";
    return JSON.parse(atob(charge.replace(/-/g, "+").replace(/_/g, "/"))) as Revendications;
  }
}
