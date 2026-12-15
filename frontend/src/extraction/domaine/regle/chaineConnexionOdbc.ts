import type { CompteOdbcEmis, CompteOdbcRattache, PointAccesOdbc } from "../modele/CompteOdbc";

/**
 * Chaîne de connexion du pilote ODBC PostgreSQL (psqlODBC, ST-74 CA-4) : chiffrement exigé ; les valeurs générées par la plateforme ne
 * contiennent aucun caractère à échapper (« ; », « { », « } »).
 */
export function chaineConnexionOdbc(point: PointAccesOdbc, compte: CompteOdbcEmis): string {
  return `Driver={PostgreSQL Unicode};Server=${point.hote};Port=${String(point.port)};Database=${point.base};`
    + `Uid=${compte.nom};Pwd=${compte.motDePasse};SSLMode=require;`;
}

/**
 * Chaîne de connexion du pilote ODBC de SQL Server pour une identité Entra ID (ST-77) : authentification interactive, donc MFA et accès
 * conditionnel de l'organisme ; aucun mot de passe. L'identité, contrôlée par le serveur, ne contient aucun caractère à échapper.
 */
export function chaineConnexionEntra(point: PointAccesOdbc, compte: CompteOdbcRattache): string {
  return `Driver={ODBC Driver 18 for SQL Server};Server=tcp:${point.hote},${String(point.port)};Database=${point.base};`
    + `Uid=${compte.nom};Authentication=ActiveDirectoryInteractive;Encrypt=yes;`;
}
