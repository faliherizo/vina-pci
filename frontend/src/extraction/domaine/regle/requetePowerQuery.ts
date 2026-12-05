/** Chemin du flux des cas, dé-identifié (ST-45, ADR 0049). */
export const CHEMIN_FLUX_CAS = "/api/v1/analytique/flux/cas";

/**
 * Requête Power Query (langage M) à coller dans Excel ou Power BI (« Requête vide », puis « Éditeur avancé ») : lit le flux des cas avec
 * la clé en en-tête, jamais dans l'adresse (une adresse se retrouve dans les journaux et l'historique), sur l'année civile donnée ;
 * le programme reste à choisir par la personne.
 */
export function requetePowerQuery(origine: string, cle: string, annee: number): string {
  const an = String(annee);
  return [
    "let",
    `    Source = Csv.Document(Web.Contents("${origine}${CHEMIN_FLUX_CAS}",`,
    `        [Query = [programmeId = "<programme>", debut = "${an}-01-01", fin = "${an}-12-31"],`,
    `         Headers = [Authorization = "Bearer ${cle}"]]), [Encoding = 65001]),`,
    "    Tableau = Table.PromoteHeaders(Source)",
    "in",
    "    Tableau",
  ].join("\n");
}
