package ca.vinaitsolution.pci.notification.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.notification.domaine.valeur.AdresseCourriel;
import ca.vinaitsolution.pci.notification.domaine.valeur.TypeNotification;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

/** Borne des destinataires : le maximum par type est accepté. */
class BornesDestinatairesTest {

    @Test
    void doitAccepterLeMaximumDeDestinatairesParType() {
        // Arrange
        Set<AdresseCourriel> adresses = IntStream.range(0, Destinataires.MAXIMUM)
                .mapToObj(rang -> new AdresseCourriel("p" + rang + "@exemple.ca")).collect(Collectors.toSet());

        // Act
        Destinataires resultat = new Destinataires(new LocataireId(UUID.randomUUID()),
                Map.of(TypeNotification.ALERTE_PORTEUR, adresses));

        // Assert
        assertThat(resultat).extracting(destinataires -> destinataires.pour(TypeNotification.ALERTE_PORTEUR).size()).isEqualTo(Destinataires.MAXIMUM);
    }
}
