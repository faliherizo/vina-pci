package ca.vinaitsolution.pci.commun.infrastructure.persistance;

import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

import javax.sql.DataSource;

/** {@link DroitsVersionLigneContrat} sur PostgreSQL : droits par colonne lus dans le catalogue par {@code has_column_privilege}. */
class DroitsVersionLignePostgresTest extends IntegrationPostgres implements DroitsVersionLigneContrat {

    @Autowired
    private DataSource source;

    @Override
    public JdbcClient application() {
        return JdbcClient.create(source);
    }

    @Override
    public String requeteTablesModifiablesSansVersion() {
        return """
                SELECT n.nspname || '.' || c.relname
                FROM pg_attribute a
                JOIN pg_class c ON c.oid = a.attrelid
                JOIN pg_namespace n ON n.oid = c.relnamespace
                WHERE a.attname = 'version_ligne' AND NOT a.attisdropped AND c.relkind IN ('r', 'p')
                  AND has_any_column_privilege(c.oid, 'UPDATE')
                  AND NOT has_column_privilege(c.oid, a.attnum, 'UPDATE')
                """;
    }
}
