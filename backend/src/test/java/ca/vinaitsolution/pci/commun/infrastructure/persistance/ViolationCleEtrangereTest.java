package ca.vinaitsolution.pci.commun.infrastructure.persistance;

import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/** ADR 0039 : la violation de clé étrangère est reconnue sur les trois moteurs, sous toute enveloppe, et rien d'autre. */
class ViolationCleEtrangereTest {

    static Stream<Arguments> violations() {
        return Stream.of(
                Arguments.of("classement d'Hibernate", new ConstraintViolationException("fk", new SQLException("fk"), "sql",
                        ConstraintViolationException.ConstraintKind.FOREIGN_KEY, "attribution_role_fk")),
                Arguments.of("PostgreSQL", new SQLException("fk", "23503")),
                Arguments.of("SQL Server", new SQLException("fk", "23000", 547)),
                Arguments.of("Oracle, parent supprimé", new SQLException("fk", "23000", 2292)),
                Arguments.of("Oracle, parent absent", new SQLException("fk", "23000", 2291)));
    }

    static Stream<Arguments> autresErreurs() {
        return Stream.of(
                Arguments.of("unicité classée par Hibernate", new ConstraintViolationException("uk", new SQLException("uk"), "sql",
                        ConstraintViolationException.ConstraintKind.UNIQUE, "role_code_uk")),
                Arguments.of("unicité PostgreSQL", new SQLException("uk", "23505")),
                Arguments.of("autre code SQL Server", new SQLException("uk", "23000", 2627)),
                Arguments.of("erreur sans cause SQL", new IllegalStateException("panne")));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("violations")
    void doitReconnaitreLaViolationSousUneEnveloppe(String moteur, Exception cause) {
        // Arrange
        RuntimeException enveloppee = new IllegalStateException("flush", cause);

        // Act
        boolean violation = ViolationCleEtrangere.estEnCause(enveloppee);

        // Assert
        assertThat(violation).as(moteur).isTrue();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("autresErreurs")
    void doitIgnorerToutAutreErreur(String nature, Exception cause) {
        // Arrange
        RuntimeException enveloppee = new IllegalStateException("flush", cause);

        // Act
        boolean violation = ViolationCleEtrangere.estEnCause(enveloppee);

        // Assert
        assertThat(violation).as(nature).isFalse();
    }

    @Test
    void doitTraduireLaViolationEnExceptionMetier() {
        // Arrange
        RuntimeException enveloppee = new IllegalStateException("flush", new SQLException("fk", "23503"));

        // Act
        RuntimeException traduite = ViolationCleEtrangere.traduire(enveloppee, () -> new IllegalArgumentException("métier"));

        // Assert
        assertThat(traduite).isInstanceOf(IllegalArgumentException.class).hasMessage("métier");
    }

    @Test
    void doitRendreIntacteUneAutreErreur() {
        // Arrange
        RuntimeException autre = new IllegalStateException("panne");

        // Act
        RuntimeException traduite = ViolationCleEtrangere.traduire(autre, () -> new IllegalArgumentException("métier"));

        // Assert
        assertThat(traduite).isSameAs(autre);
    }
}
