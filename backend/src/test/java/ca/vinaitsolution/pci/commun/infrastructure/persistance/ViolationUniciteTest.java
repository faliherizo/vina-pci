package ca.vinaitsolution.pci.commun.infrastructure.persistance;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.dao.DuplicateKeyException;

import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

/** ADR 0009 : la violation d'unicité est retrouvée même enveloppée par Spring Data JPA / Hibernate, et rien d'autre n'est traduit. */
class ViolationUniciteTest {

    @Test
    void doitTraduireUneViolationEnveloppee() {
        // Arrange
        RuntimeException enveloppee = new IllegalStateException("action", new DuplicateKeyException("unicité"));

        // Act
        RuntimeException traduite = ViolationUnicite.traduire(enveloppee, () -> new IllegalArgumentException("métier"));

        // Assert
        assertThat(traduite).isInstanceOf(IllegalArgumentException.class).hasMessage("métier");
    }

    @Test
    void doitReconnaitreLEtatSqlDUniciteSousHibernate() {
        // Arrange
        RuntimeException hibernate = new IllegalStateException("flush", new SQLException("doublon", "23505"));

        // Act
        boolean unicite = ViolationUnicite.estEnCause(hibernate);

        // Assert
        assertThat(unicite).isTrue();
    }

    @ParameterizedTest
    @ValueSource(ints = {2627, 2601})
    void doitReconnaitreLesErreursDUniciteDeSqlServer(int code) {
        // Arrange
        RuntimeException hibernate = new IllegalStateException("flush", new SQLException("doublon", "23000", code));

        // Act
        boolean unicite = ViolationUnicite.estEnCause(hibernate);

        // Assert
        assertThat(unicite).isTrue();
    }

    @Test
    void doitIgnorerUneAutreErreurDIntegriteDeSqlServer() {
        // Arrange
        RuntimeException contrainte = new IllegalStateException("flush", new SQLException("clé étrangère", "23000", 547));

        // Act
        boolean unicite = ViolationUnicite.estEnCause(contrainte);

        // Assert
        assertThat(unicite).isFalse();
    }

    @Test
    void doitIgnorerUnAutreEtatSql() {
        // Arrange
        RuntimeException contrainte = new IllegalStateException("flush", new SQLException("clé étrangère", "23503"));

        // Act
        boolean unicite = ViolationUnicite.estEnCause(contrainte);

        // Assert
        assertThat(unicite).isFalse();
    }

    @Test
    void doitLaisserIntacteUneAutreErreur() {
        // Arrange
        RuntimeException autre = new IllegalStateException("panne", new RuntimeException("cause"));

        // Act
        RuntimeException traduite = ViolationUnicite.traduire(autre, () -> new IllegalArgumentException("métier"));

        // Assert
        assertThat(traduite).isSameAs(autre);
    }
}
