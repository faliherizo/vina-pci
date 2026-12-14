import type { CompteOdbcEmis, PointAccesOdbc } from "../modele/CompteOdbc";

/**
 * Chaîne de connexion du pilote ODBC PostgreSQL (psqlODBC, ST-74 CA-4) : chiffrement exigé ; les valeurs générées par la plateforme ne
 * contiennent aucun caractère à échapper (« ; », « { », « } »).
 */
export function chaineConnexionOdbc(point: PointAccesOdbc, compte: CompteOdbcEmis): string {
  return `Driver={PostgreSQL Unicode};Server=${point.hote};Port=${String(point.port)};Database=${point.base};`
    + `Uid=${compte.nom};Pwd=${compte.motDePasse};SSLMode=require;`;
}
