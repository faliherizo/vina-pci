package ca.vinaitsolution.pci.exposition.infrastructure.persistance.sql;

/**
 * ST-21 : interventions d'un type commencées dans la période à l'installation, par code de l'axe (requêtes paramétrées, RLS). Le nom
 * d'un chirurgien n'est jamais lu ici : il vient du catalogue du tenant (ST-37, ADR 0046).
 */
public final class InterventionsSql {

    private static final String BASE = " FROM exposition.exposition e WHERE e.locataire_id = :locataire AND e.type_id = :type "
            + "AND e.installation_id = :installation AND CAST(e.debut AS date) >= :debut AND CAST(e.debut AS date) <= :fin";
    public static final String PAR_CHIRURGIEN = "SELECT e.chirurgien_code AS code, COUNT(*) AS nombre" + BASE
            + " AND e.chirurgien_code IS NOT NULL GROUP BY e.chirurgien_code";
    public static final String PAR_TYPE_CHIRURGIE = "SELECT e.type_chirurgie_code AS code, COUNT(*) AS nombre"
            + BASE + " AND e.type_chirurgie_code IS NOT NULL GROUP BY e.type_chirurgie_code";

    private InterventionsSql() {
    }
}
