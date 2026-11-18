/** Profil proposé par la connexion de démonstration (ADR 0018) : code, libellés par langue, portée. */
export interface ProfilConnexion {
  readonly code: string;
  readonly libelles: Readonly<Record<string, string>>;
  readonly portee: "locataire" | "plateforme";
}
