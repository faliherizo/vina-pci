package ca.vinaitsolution.pci.conventions;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Cliquet de portabilité (ADR 0039) : aucun nouveau fichier ne lie la plateforme à PostgreSQL hors du paquet du dialecte, et un
 * fichier migré doit sortir de la liste de dette. La dette ne fait que diminuer.
 */
class PortabiliteSgbdTest {

    @Test
    void doitLimiterLeSqlPostgresqlALaDetteRecensee() {
        // Arrange
        Map<String, String> dette = DettePortabiliteSgbd.SQL_POSTGRESQL;

        // Act
        Map<String, String> constate = InventaireSqlNatif.resumeSqlPostgresql();

        // Assert
        assertThat(constate).isEqualTo(dette);
    }

    @Test
    void doitLimiterJdbcClientALaDetteRecensee() {
        // Arrange
        Set<String> dette = DettePortabiliteSgbd.JDBC_CLIENT;

        // Act
        Set<String> constate = InventaireSqlNatif.jdbcClient();

        // Assert
        assertThat(constate).isEqualTo(dette);
    }

    @Test
    void doitReconnaitreLesConstructionsPropresAPostgresql() {
        // Arrange
        String sql = "SELECT id::uuid FROM t ORDER BY id LIMIT :taille OFFSET :saut ON CONFLICT DO NOTHING";

        // Act
        Set<String> trouvees = InventaireSqlNatif.constructionsDe(sql);

        // Assert
        assertThat(trouvees).containsExactly("LIMIT", "OFFSET", "ON CONFLICT", "transtypage ::");
    }

    @Test
    void doitIgnorerLeSqlPortable() {
        // Arrange
        String sql = "SELECT p FROM Patient p WHERE p.locataireId = :locataire ORDER BY p.nom";

        // Act
        Set<String> trouvees = InventaireSqlNatif.constructionsDe(sql);

        // Assert
        assertThat(trouvees).isEmpty();
    }
}
