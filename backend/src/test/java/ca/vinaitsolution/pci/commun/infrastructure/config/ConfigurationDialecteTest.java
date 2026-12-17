package ca.vinaitsolution.pci.commun.infrastructure.config;

import ca.vinaitsolution.pci.commun.infrastructure.sgbd.postgresql.DialectePostgresql;
import ca.vinaitsolution.pci.commun.infrastructure.sgbd.sqlserver.DialecteSqlServer;
import org.hibernate.dialect.Dialect;
import org.hibernate.engine.jdbc.dialect.spi.DialectResolutionInfo;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Le dialecte de la plateforme suit le moteur annoncé par le pilote et garde la clé de partition du tenant hors de la clé primaire du
 * modèle Hibernate (ADR 0068) ; un autre moteur revient à la détection standard.
 */
class ConfigurationDialecteTest {

    private final ConfigurationDialecte resolveur = new ConfigurationDialecte();

    @Test
    void doitChoisirLeDialecteDeLaPlateformePourPostgresql() {
        // Arrange
        DialectResolutionInfo postgresql = new MoteurAnnonce("PostgreSQL", 17);

        // Act
        Dialect dialecte = resolveur.resolveDialect(postgresql);

        // Assert
        assertThat(dialecte).isInstanceOf(DialectePostgresql.class);
        assertThat(dialecte.addPartitionKeyToPrimaryKey()).isFalse();
        assertThat(dialecte.getVersion().getMajor()).isEqualTo(17);
    }

    @Test
    void doitChoisirLeDialecteDeLaPlateformePourSqlServer() {
        // Arrange
        DialectResolutionInfo sqlServer = new MoteurAnnonce("Microsoft SQL Server", 16);

        // Act
        Dialect dialecte = resolveur.resolveDialect(sqlServer);

        // Assert
        assertThat(dialecte).isInstanceOf(DialecteSqlServer.class);
        assertThat(dialecte.addPartitionKeyToPrimaryKey()).isFalse();
        assertThat(dialecte.getVersion().getMajor()).isEqualTo(16);
    }

    @Test
    void doitLaisserUnAutreMoteurALaDetectionStandard() {
        // Arrange
        DialectResolutionInfo oracle = new MoteurAnnonce("Oracle", 23);

        // Act
        Dialect dialecte = resolveur.resolveDialect(oracle);

        // Assert
        assertThat(dialecte).isNull();
    }

    @Test
    void doitLaisserUnMoteurAnonymeALaDetectionStandard() {
        // Arrange
        DialectResolutionInfo anonyme = new MoteurAnnonce(null, 0);

        // Act
        Dialect dialecte = resolveur.resolveDialect(anonyme);

        // Assert
        assertThat(dialecte).isNull();
    }

    /** Ce que le pilote JDBC annonce de son moteur. */
    private record MoteurAnnonce(String nom, int majeure) implements DialectResolutionInfo {

        @Override
        public String getDatabaseName() {
            return nom;
        }

        @Override
        public String getDatabaseVersion() {
            return majeure + ".0";
        }

        @Override
        public int getDatabaseMajorVersion() {
            return majeure;
        }

        @Override
        public int getDatabaseMinorVersion() {
            return 0;
        }

        @Override
        public String getDriverName() {
            return nom;
        }

        @Override
        public int getDriverMajorVersion() {
            return majeure;
        }

        @Override
        public int getDriverMinorVersion() {
            return 0;
        }

        @Override
        public String getSQLKeywords() {
            return "";
        }
    }
}
