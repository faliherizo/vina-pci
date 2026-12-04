package ca.vinaitsolution.pci.integration.infrastructure.evenement;

import ca.vinaitsolution.pci.integration.domaine.evenement.MessageEnException;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.journal.JournalSiem;
import ca.vinaitsolution.pci.support.JournalCapture;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** ST-40, R-1 : chaque message d'interface en exception est annoncé au SIEM comme un échec, connecteur seulement. */
class MessageEnExceptionSiemEcouteurTest {

    private static final UUID TENANT = UUID.fromString("0f3c2b1a-0000-4000-8000-0000000000a1");
    private final MessageEnExceptionSiemEcouteur ecouteur = new MessageEnExceptionSiemEcouteur(new JournalSiem());

    @Test
    void doitRelayerUnMessageDIntegrationEnExceptionCommeUnEchec() {
        // Arrange
        UUID connecteur = UUID.randomUUID();
        JournalCapture capture = JournalCapture.de(JournalSiem.class);

        // Act
        ecouteur.annoncer(new MessageEnException(new LocataireId(TENANT), connecteur));

        // Assert
        capture.close();
        assertThat(JournalCapture.champs(capture.lignes().getFirst())).containsEntry("event.category", "process")
                .containsEntry("event.action", "message-integration-en-exception").containsEntry("event.outcome", "failure")
                .containsEntry("labels.connecteur", connecteur.toString());
    }
}
