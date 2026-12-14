package ca.vinaitsolution.pci.commun.infrastructure.sgbd.postgresql;

import ca.vinaitsolution.pci.commun.infrastructure.sgbd.CatalogueIsolement;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.util.List;

/** Catalogue PostgreSQL : RLS activée ({@code relrowsecurity}), forcée ({@code relforcerowsecurity}), politique, droit DELETE. */
@Component
@ConditionalOnProperty(name = "pci.sgbd.moteur", havingValue = "postgresql", matchIfMissing = true)
public class CatalogueIsolementPostgresql implements CatalogueIsolement {

    static final String TABLES = "SELECT n.nspname || '.' || c.relname AS nom, c.relrowsecurity AS active, c.relforcerowsecurity AS forcee, "
            + "EXISTS (SELECT 1 FROM pg_policy p WHERE p.polrelid = c.oid) AS politique, has_table_privilege(c.oid, 'DELETE') AS suppression "
            + "FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace "
            + "WHERE c.relkind = 'r' AND n.nspname NOT IN ('pg_catalog', 'information_schema', 'public') "
            + "AND EXISTS (SELECT 1 FROM pg_attribute a WHERE a.attrelid = c.oid AND a.attname = 'locataire_id' AND NOT a.attisdropped) "
            + "ORDER BY 1 LIMIT :maximum";
    static final String CONTOURNEMENT = "SELECT rolbypassrls OR rolsuper FROM pg_roles WHERE rolname = current_user";

    private final JdbcClient jdbc;

    public CatalogueIsolementPostgresql(JdbcClient jdbc) {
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
