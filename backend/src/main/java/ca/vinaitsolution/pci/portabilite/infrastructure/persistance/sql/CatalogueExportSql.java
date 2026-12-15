package ca.vinaitsolution.pci.portabilite.infrastructure.persistance.sql;

/**
 * Requêtes du catalogue normalisé ({@code INFORMATION_SCHEMA}, SQL:2016) pour l'export de portabilité (ADR 0016), identiques sur
 * PostgreSQL et SQL Server : noms en majuscules non cités (PostgreSQL les replie en minuscules, la collation sensible à la casse de
 * SQL Server les exige tels quels). Le catalogue ne liste que les objets accessibles au rôle applicatif.
 */
public final class CatalogueExportSql {

    /** Tables de base portant {@code locataire_id}, hors schémas système des deux moteurs et registre des tenants. */
    public static final String TABLES_DU_TENANT = "SELECT C.TABLE_SCHEMA, C.TABLE_NAME FROM INFORMATION_SCHEMA.COLUMNS C "
            + "JOIN INFORMATION_SCHEMA.TABLES T ON T.TABLE_SCHEMA = C.TABLE_SCHEMA AND T.TABLE_NAME = C.TABLE_NAME "
            + "WHERE C.COLUMN_NAME = 'locataire_id' AND T.TABLE_TYPE = 'BASE TABLE' AND C.TABLE_SCHEMA NOT IN ('public', 'locataire', "
            + "'pg_catalog', 'information_schema', 'dbo', 'sys', 'INFORMATION_SCHEMA') ORDER BY C.TABLE_SCHEMA, C.TABLE_NAME";

    /** Colonnes d'une table, dans l'ordre de déclaration. */
    public static final String COLONNES = "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ? "
            + "ORDER BY ORDINAL_POSITION";

    private CatalogueExportSql() {
    }
}
