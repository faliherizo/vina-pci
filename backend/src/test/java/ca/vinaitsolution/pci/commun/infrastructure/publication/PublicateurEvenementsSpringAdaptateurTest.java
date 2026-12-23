package ca.vinaitsolution.pci.commun.infrastructure.publication;

import ca.vinaitsolution.pci.commun.domaine.evenement.EvenementDomaine;
import ca.vinaitsolution.pci.commun.infrastructure.publication.adaptateur.PublicateurEvenementsSpringAdaptateur;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/** Publication des événements de domaine : confiée telle quelle au bus d'événements du processus. */
class PublicateurEvenementsSpringAdaptateurTest {

    @Test
    void doitConfierLEvenementAuBusDuProcessus() {
        // Arrange
        ApplicationEventPublisher bus = mock(ApplicationEventPublisher.class);
        EvenementDomaine evenement = mock(EvenementDomaine.class);

        // Act
        new PublicateurEvenementsSpringAdaptateur(bus).publier(evenement);

        // Assert
        verify(bus).publishEvent(evenement);
    }
}
