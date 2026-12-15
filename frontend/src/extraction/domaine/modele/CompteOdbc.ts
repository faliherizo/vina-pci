/** Mot de passe remis par la plateforme, ou identité Entra ID de l'organisme sans secret détenu par la plateforme (ST-77). */
export type ModeCompteOdbc = "MOT_DE_PASSE" | "ENTRA";

/** Compte ODBC actif du tenant (ST-74, ADR 0064) : jamais son mot de passe. */
export interface CompteOdbc {
  readonly nom: string;
  readonly libelle: string;
  readonly creePar: string;
  readonly creeLe: string;
  readonly renouveleLe: string | null;
  readonly mode: ModeCompteOdbc;
}

/** Paramètres à saisir dans le pilote ODBC : le schéma lisible est toujours « rapports ». */
export interface PointAccesOdbc {
  readonly hote: string;
  readonly port: number;
  readonly base: string;
  readonly schema: string;
}

/** Comptes actifs du tenant, bornés par le plafond (donc non paginés), avec le point d'accès commun et les modes offerts (ST-77). */
export interface ComptesOdbc {
  readonly comptes: readonly CompteOdbc[];
  readonly pointAcces: PointAccesOdbc;
  readonly plafond: number;
  readonly modesOfferts: readonly ModeCompteOdbc[];
}

/** Identité Entra ID tout juste rattachée (ST-77) : aucun secret à remettre. */
export interface CompteOdbcRattache {
  readonly nom: string;
}

/** Compte tout juste créé ou renouvelé : le mot de passe n'est montré qu'une fois. */
export interface CompteOdbcEmis {
  readonly nom: string;
  readonly motDePasse: string;
}
