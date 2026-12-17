package ca.vinaitsolution.pci.commun.infrastructure.persistance;

import jakarta.persistence.OptimisticLockException;
import org.hibernate.StaleObjectStateException;
import org.junit.jupiter.api.Test;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

/** ADR 0069 : une version périmée se reconnaît quelle que soit la couche qui l'enveloppe ; aucune autre erreur n'en est une. */
class VersionPerimeeTest {

    @Test
    void doitReconnaitreLaVersionPerimeeDeHibernateEnveloppee() {
        // Arrange
        RuntimeException erreur = new IllegalStateException("enveloppe", new StaleObjectStateException("PrecautionJpa", "id"));

        // Act
        boolean perimee = VersionPerimee.estEnCause(erreur);

        // Assert
        assertThat(perimee).isTrue();
    }

    @Test
    void doitReconnaitreLaVersionPerimeeDeJpa() {
        // Arrange
        RuntimeException erreur = new OptimisticLockException("ligne modifiée");

        // Act
        boolean perimee = VersionPerimee.estEnCause(erreur);

        // Assert
        assertThat(perimee).isTrue();
    }

    @Test
    void doitReconnaitreLaVersionPerimeeDeSpring() {
        // Arrange
        RuntimeException erreur = new ObjectOptimisticLockingFailureException("PrecautionJpa", "id");

        // Act
        boolean perimee = VersionPerimee.estEnCause(erreur);

        // Assert
        assertThat(perimee).isTrue();
    }

    @Test
    void doitIgnorerUneAutreErreur() {
        // Arrange
        RuntimeException erreur = new IllegalStateException("autre", new SQLException("deadlock", "40P01"));

        // Act
        boolean perimee = VersionPerimee.estEnCause(erreur);

        // Assert
        assertThat(perimee).isFalse();
    }
}
