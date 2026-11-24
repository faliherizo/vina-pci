package ca.vinaitsolution.pci.exposition.infrastructure.persistance.sql;

/** ST-21 : interventions d'un type commencées dans la période à l'installation, par valeur de l'axe (requêtes paramétrées, RLS). */
public final class InterventionsSql {

    private static final String BASE = " FROM exposition.exposition e WHERE e.locataire_id = :locataire AND e.type_id = :type "
            + "AND e.installation_id = :installation AND CAST(e.debut AS date) >= :debut AND CAST(e.debut AS date) <= :fin";
    public static final String PAR_CHIRURGIEN = "SELECT e.chirurgien_code AS code, MAX(e.chirurgien_nom) AS nom, COUNT(*) AS nombre" + BASE
            + " AND e.chirurgien_code IS NOT NULL GROUP BY e.chirurgien_code";
    public static final String PAR_TYPE_CHIRURGIE = "SELECT e.type_chirurgie_code AS code, CAST(NULL AS VARCHAR) AS nom, COUNT(*) AS nombre"
            + BASE + " AND e.type_chirurgie_code IS NOT NULL GROUP BY e.type_chirurgie_code";

    private InterventionsSql() {
    }
}
