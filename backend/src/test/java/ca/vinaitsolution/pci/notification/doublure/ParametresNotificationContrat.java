package ca.vinaitsolution.pci.notification.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.notification.domaine.entite.ParametresNotification;
import ca.vinaitsolution.pci.notification.domaine.port.ParametresNotificationRepository;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat des paramètres des notifications (ST-32, R-5), exécuté contre la doublure et contre Spring Data JPA. */
public interface ParametresNotificationContrat {

    ParametresNotificationRepository parametres();

    @Test
    default void doitGarderLeCourrielActifParDefaut() {
        // Act
        ParametresNotification lus = parametres().charger(new LocataireId(UUID.randomUUID()));

        // Assert
        assertThat(lus.estCourrielActif()).isTrue();
    }

    @Test
    default void doitRemplacerLeChoixDuTenantSeulement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        LocataireId autre = new LocataireId(UUID.randomUUID());
        parametres().enregistrer(new ParametresNotification(locataire, false));
        parametres().enregistrer(new ParametresNotification(autre, false));

        // Act
        parametres().enregistrer(new ParametresNotification(locataire, true));

        // Assert
        assertThat(parametres().charger(locataire).estCourrielActif()).isTrue();
        assertThat(parametres().charger(autre).estCourrielActif()).isFalse();
    }
}
