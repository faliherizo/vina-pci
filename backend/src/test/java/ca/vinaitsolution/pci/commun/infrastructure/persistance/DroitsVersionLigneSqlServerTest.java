package ca.vinaitsolution.pci.commun.infrastructure.persistance;

import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

import javax.sql.DataSource;

/** {@link DroitsVersionLigneContrat} sur SQL Server : droits par colonne lus par {@code HAS_PERMS_BY_NAME}. */
class DroitsVersionLigneSqlServerTest extends IntegrationSqlServer implements DroitsVersionLigneContrat {

    @Autowired
    private DataSource source;

    @Override
    public JdbcClient application() {
        return JdbcClient.create(source);
    }

    @Override
    public String requeteTablesModifiablesSansVersion() {
        return """
                SELECT c.TABLE_SCHEMA + '.' + c.TABLE_NAME
                FROM INFORMATION_SCHEMA.COLUMNS c
                WHERE c.COLUMN_NAME = 'version_ligne'
                  AND EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS d
                              WHERE d.TABLE_SCHEMA = c.TABLE_SCHEMA AND d.TABLE_NAME = c.TABLE_NAME
                                AND HAS_PERMS_BY_NAME(QUOTENAME(d.TABLE_SCHEMA) + '.' + QUOTENAME(d.TABLE_NAME), 'OBJECT', 'UPDATE',
                                                      d.COLUMN_NAME, 'COLUMN') = 1)
                  AND HAS_PERMS_BY_NAME(QUOTENAME(c.TABLE_SCHEMA) + '.' + QUOTENAME(c.TABLE_NAME), 'OBJECT', 'UPDATE',
                                        'version_ligne', 'COLUMN') = 0
                """;
    }
}
