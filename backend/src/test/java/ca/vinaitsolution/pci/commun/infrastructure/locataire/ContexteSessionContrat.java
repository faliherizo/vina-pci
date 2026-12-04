package ca.vinaitsolution.pci.commun.infrastructure.locataire;

import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contrat du port {@link ContexteSession} (ADR 0039), à exécuter contre l'implémentation de chaque moteur : la variable déclarée est
 * lue par la base dans la même transaction, et oubliée après elle (aucune fuite vers la requête suivante sur la même connexion).
 */
public interface ContexteSessionContrat {

    ContexteSession session();

    TransactionTemplate transaction();

    /** Valeur de la variable telle que la base la voit dans la transaction courante. */
    String lire(VariableSession variable);

    @Test
    default void doitRendreLaVariableVisibleDansLaTransaction() {
        // Arrange
        String locataire = UUID.randomUUID().toString();

        // Act
        String lue = transaction().execute(statut -> {
            session().declarer(VariableSession.LOCATAIRE, locataire);
            return lire(VariableSession.LOCATAIRE);
        });

        // Assert
        assertThat(lue).isEqualTo(locataire);
    }

    @Test
    default void doitOublierLaVariableApresLaTransaction() {
        // Arrange
        transaction().executeWithoutResult(statut -> session().declarer(VariableSession.PORTEE, "plateforme"));

        // Act
        String lue = transaction().execute(statut -> lire(VariableSession.PORTEE));

        // Assert
        assertThat(lue).isNullOrEmpty();
    }
}
