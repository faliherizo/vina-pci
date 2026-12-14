package ca.vinaitsolution.pci.commun.infrastructure.sgbd.sqlserver;

import ca.vinaitsolution.pci.commun.infrastructure.sgbd.CatalogueIsolement;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Catalogue SQL Server (ADR 0067) : une politique de sécurité activée filtre la table (prédicat {@code FILTER}) ; les prédicats
 * {@code BLOCK} imposent le tenant aux écritures, l'équivalent de {@code WITH CHECK} et de la RLS forcée de PostgreSQL. Le rôle
 * contourne l'isolement s'il peut modifier ou désactiver une politique.
 */
@Component
@ConditionalOnProperty(name = "pci.sgbd.moteur", havingValue = "sqlserver")
public class CatalogueIsolementSqlServer implements CatalogueIsolement {

    private static final String PREDICAT = "SELECT 1 FROM sys.security_predicates p JOIN sys.security_policies sp "
            + "ON sp.object_id = p.object_id WHERE p.target_object_id = t.object_id AND sp.is_enabled = 1";
    static final String TABLES = "SELECT TOP (:maximum) s.name + '.' + t.name AS nom, "
            + "CAST(CASE WHEN EXISTS (" + PREDICAT + ") THEN 1 ELSE 0 END AS BIT) AS active, "
            + "CAST(CASE WHEN EXISTS (" + PREDICAT + " AND p.predicate_type_desc = 'BLOCK') THEN 1 ELSE 0 END AS BIT) AS forcee, "
            + "CAST(CASE WHEN EXISTS (" + PREDICAT + " AND p.predicate_type_desc = 'FILTER') THEN 1 ELSE 0 END AS BIT) AS politique, "
            + "CAST(ISNULL(HAS_PERMS_BY_NAME(QUOTENAME(s.name) + '.' + QUOTENAME(t.name), 'OBJECT', 'DELETE'), 0) AS BIT) AS suppression "
            + "FROM sys.tables t JOIN sys.schemas s ON s.schema_id = t.schema_id "
            + "WHERE EXISTS (SELECT 1 FROM sys.columns c WHERE c.object_id = t.object_id AND c.name = 'locataire_id') "
            + "ORDER BY nom";
    static final String CONTOURNEMENT = "SELECT CAST(CASE WHEN IS_SRVROLEMEMBER('sysadmin') = 1 OR IS_MEMBER('db_owner') = 1 "
            + "OR HAS_PERMS_BY_NAME(NULL, 'DATABASE', 'ALTER ANY SECURITY POLICY') = 1 THEN 1 ELSE 0 END AS BIT)";

    private final JdbcClient jdbc;

    public CatalogueIsolementSqlServer(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Table> tables() {
        return jdbc.sql(TABLES).param("maximum", MAXIMUM).query((ligne, rang) -> new Table(ligne.getString("nom"),
                ligne.getBoolean("active"), ligne.getBoolean("forcee"), ligne.getBoolean("politique"), ligne.getBoolean("suppression")))
                .list();
    }

    @Override
    public boolean roleContourne() {
        return jdbc.sql(CONTOURNEMENT).query(Boolean.class).single();
    }
}
