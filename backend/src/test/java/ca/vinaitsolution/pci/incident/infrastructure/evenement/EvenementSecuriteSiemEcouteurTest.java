package ca.vinaitsolution.pci.incident.infrastructure.evenement;

import ca.vinaitsolution.pci.incident.domaine.evenement.EvenementSecuriteSignale;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.journal.JournalSiem;
import ca.vinaitsolution.pci.support.JournalCapture;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** ST-40, R-1 : chaque événement de sécurité détecté est annoncé au SIEM. */
class EvenementSecuriteSiemEcouteurTest {

    private static final UUID TENANT = UUID.fromString("0f3c2b1a-0000-4000-8000-0000000000a1");
    private final EvenementSecuriteSiemEcouteur ecouteur = new EvenementSecuriteSiemEcouteur(new JournalSiem());

    @Test
    void doitRelayerUnEvenementDeSecurite() {
        // Arrange
        UUID evenement = UUID.randomUUID();
        JournalCapture capture = JournalCapture.de(JournalSiem.class);

        // Act
        ecouteur.annoncer(new EvenementSecuriteSignale(new LocataireId(TENANT), evenement));

        // Assert
        capture.close();
        assertThat(JournalCapture.champs(capture.lignes().getFirst())).containsEntry("event.category", "intrusion_detection")
                .containsEntry("event.action", "evenement-securite-signale").containsEntry("event.outcome", "success")
                .containsEntry("event.id", evenement.toString()).containsEntry("organization.id", TENANT.toString());
    }
}
