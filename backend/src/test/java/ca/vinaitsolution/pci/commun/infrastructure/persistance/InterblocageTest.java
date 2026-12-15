package ca.vinaitsolution.pci.commun.infrastructure.persistance;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

/** ST-77 : la victime d'un interblocage est reconnue sur les deux moteurs, même enveloppée, et rien d'autre ne l'est. */
class InterblocageTest {

    @Test
    void doitReconnaitreLaVictimeSqlServerEnveloppee() {
        // Arrange
        RuntimeException spring = new IllegalStateException("procédure", new SQLException("deadlock victim", "40001", 1205));

        // Act
        boolean interblocage = Interblocage.estEnCause(spring);

        // Assert
        assertThat(interblocage).isTrue();
    }

    @Test
    void doitReconnaitreLaVictimePostgresql() {
        // Arrange
        RuntimeException hibernate = new IllegalStateException("flush", new SQLException("deadlock detected", "40P01"));

        // Act
        boolean interblocage = Interblocage.estEnCause(hibernate);

        // Assert
        assertThat(interblocage).isTrue();
    }

    @Test
    void doitIgnorerUneAutreErreurDeLaBase() {
        // Arrange
        RuntimeException unicite = new IllegalStateException("flush", new SQLException("doublon", "23000", 2627));

        // Act
        boolean interblocage = Interblocage.estEnCause(unicite);

        // Assert
        assertThat(interblocage).isFalse();
    }

    @Test
    void doitIgnorerUneErreurSansCauseSql() {
        // Arrange
        RuntimeException metier = new IllegalArgumentException("refus");

        // Act
        boolean interblocage = Interblocage.estEnCause(metier);

        // Assert
        assertThat(interblocage).isFalse();
    }
}
