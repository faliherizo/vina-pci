import type { FournisseurJeton } from "../../application/port/FournisseurJeton";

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
    const charge = this.jetonBrut.split(".")[1] ?? "";
    const revendications = JSON.parse(atob(charge.replace(/-/g, "+").replace(/_/g, "/"))) as { locataire?: string };
    return revendications.locataire ?? "";
  }
}
