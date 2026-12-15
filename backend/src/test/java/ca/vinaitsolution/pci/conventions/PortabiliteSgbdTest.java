package ca.vinaitsolution.pci.conventions;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Portabilité stricte (ADR 0039, clôture de ST-70 d) : hors des paquets de dialecte {@code commun.infrastructure.sgbd.<moteur>},
 * aucun fichier de production ne contient de construction propre à PostgreSQL, n'écrit son SQL avec {@code JdbcClient} ni ne
 * passe une requête native à JPA. La liste de dette tenue depuis le 4 décembre 2026 est soldée et supprimée : toute exception
 * future relève d'un ADR, jamais d'une liste de tolérance.
 */
class PortabiliteSgbdTest {

    @Test
    void doitInterdireLeSqlPostgresqlHorsDesDialectes() {
        // Act
        Map<String, String> constate = InventaireSqlNatif.resumeSqlPostgresql();

        // Assert
        assertThat(constate).isEmpty();
    }

    @Test
    void doitInterdireJdbcClientHorsDesDialectes() {
        // Act
        Set<String> constate = InventaireSqlNatif.jdbcClient();

        // Assert
        assertThat(constate).isEmpty();
    }

    @Test
    void doitInterdireLesRequetesNativesHorsDesDialectes() {
        // Act
        Set<String> constate = InventaireSqlNatif.requetesNatives();

        // Assert
        assertThat(constate).isEmpty();
    }

    @Test
    void doitReconnaitreLesRequetesNativesDeJpaEtDeSpringData() {
        // Arrange
        String jpa = "entites.createNativeQuery(\"SELECT 1\")";
        String springData = "@Query(value = \"SELECT 1\", nativeQuery = true)";
        String annotation = "@NativeQuery(\"SELECT 1\")";

        // Act
        boolean reconnues = InventaireSqlNatif.estNatif(jpa) && InventaireSqlNatif.estNatif(springData)
                && InventaireSqlNatif.estNatif(annotation);

        // Assert
        assertThat(reconnues).isTrue();
    }

    @Test
    void doitAdmettreLesRequetesJpql() {
        // Arrange
        String jpql = "@Query(\"select p from PatientJpa p where p.locataireId = :locataire\")";

        // Act
        boolean natif = InventaireSqlNatif.estNatif(jpql);

        // Assert
        assertThat(natif).isFalse();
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
