import type { CibleConnexion } from "../../domaine/modele/Connexion";

/**
 * Fournisseur d'identité de l'organisation (ST-14, ADR 0026 : Keycloak fédéré à l'AD) : connexion par le flux « authorization
 * code » avec PKCE, puis renouvellement du jeton d'accès. Aucun jeton dans une URL.
 */
export interface FournisseurIdentite {
  /** Vrai si le fournisseur répond (sa configuration publique est lisible). */
  estDisponible(): Promise<boolean>;
  /**
   * Adresse de la page de connexion du fournisseur de l'organisation (par défaut, celui de démonstration) ; mémorise le vérificateur
   * PKCE, l'état, le nonce, la page de retour et le fournisseur.
   */
  adresseConnexion(retour: string, organisation?: CibleConnexion): Promise<string>;
  /** Échange le code reçu (état vérifié) contre un jeton d'accès ; rend aussi la page de retour mémorisée. */
  echanger(code: string, etat: string): Promise<{ readonly jeton: string; readonly retour: string }>;
  /** Nouveau jeton d'accès par le jeton de renouvellement mémorisé ; `null` s'il n'y en a pas ou si le fournisseur le refuse. */
  renouveler(): Promise<string | null>;
  /** Délai d'inactivité du royaume (ms), connu après une connexion par le fournisseur ; `null` pour une autre session. */
  inactivite(): number | null;
  /**
   * Fin de la session de l'onglet : oublie le jeton de renouvellement et le délai, puis, si la session a été ouverte par le
   * fournisseur, ferme aussi la sienne (déconnexion initiée par le client, OIDC RP-Initiated Logout) et y revient à `retour`
   * (chemin interne). Sans cela, « Se connecter » rouvrirait la session du fournisseur sans mot de passe.
   */
  deconnecter(retour: string): Promise<void>;
  /** Organisation désignée par le sous-domaine où le client est servi (ST-64) ; `null` hors d'un sous-domaine d'organisation. */
  organisationDeLAdresse(): string | null;
  /**
   * Vrai si le fournisseur par défaut (sans organisation) est celui de la console de l'éditeur (royaume de la plateforme, ST-64) :
   * ses comptes ne sont pas ceux d'une organisation, et la page de connexion doit le dire pour qu'on ne les confonde pas.
   */
  estConsoleParDefaut(): boolean;
}
