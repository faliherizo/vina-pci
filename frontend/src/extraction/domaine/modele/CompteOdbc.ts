/** Compte ODBC actif du tenant (ST-74, ADR 0064) : jamais son mot de passe. */
export interface CompteOdbc {
  readonly nom: string;
  readonly libelle: string;
  readonly creePar: string;
  readonly creeLe: string;
  readonly renouveleLe: string | null;
}

/** Paramètres à saisir dans le pilote ODBC : le schéma lisible est toujours « rapports ». */
export interface PointAccesOdbc {
  readonly hote: string;
  readonly port: number;
  readonly base: string;
  readonly schema: string;
}

/** Comptes actifs du tenant, bornés par le plafond (donc non paginés), avec le point d'accès commun. */
export interface ComptesOdbc {
  readonly comptes: readonly CompteOdbc[];
  readonly pointAcces: PointAccesOdbc;
  readonly plafond: number;
}

/** Compte tout juste créé ou renouvelé : le mot de passe n'est montré qu'une fois. */
export interface CompteOdbcEmis {
  readonly nom: string;
  readonly motDePasse: string;
}
