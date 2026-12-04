package ca.vinaitsolution.pci.audit.infrastructure.evenement;

import ca.vinaitsolution.pci.audit.domaine.evenement.ConsultationConsignee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.journal.JournalSiem;
import ca.vinaitsolution.pci.support.JournalCapture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** ST-40, R-1 et R-2 : chaque consultation sensible consignée est annoncée au SIEM, sans le patient consulté. */
class ConsultationSiemEcouteurTest {

    private static final UUID TENANT = UUID.fromString("0f3c2b1a-0000-4000-8000-0000000000a1");
    private final ConsultationSiemEcouteur ecouteur = new ConsultationSiemEcouteur(new JournalSiem());

    @Test
    void doitRelayerUneConsultationSensibleSansLePatient() {
        // Arrange
        UUID patient = UUID.randomUUID();
        JournalCapture capture = JournalCapture.de(JournalSiem.class);

        // Act
        ecouteur.annoncer(new ConsultationConsignee(new LocataireId(TENANT), "sujet-42", "DEMASQUAGE_IDENTIFIANT", patient));

        // Assert
        capture.close();
        assertThat(JournalCapture.champs(capture.lignes().getFirst())).isEqualTo(Map.of("event.kind", "event",
                "event.category", "database", "event.action", "demasquage-identifiant", "event.outcome", "success",
                "organization.id", TENANT.toString(), "user.id", "sujet-42"));
        assertThat(capture.lignes().getFirst().getFormattedMessage()).doesNotContain(patient.toString());
    }

    @ParameterizedTest
    @CsvSource({"DEMASQUAGE_IDENTIFIANT,demasquage-identifiant", "EXPORT_NOMINATIF,export-nominatif",
        "TRANSMISSION_EXTERNE,transmission-externe"})
    void doitDeriverLActionDeLaNatureConsignee(String nature, String action) {
        // Act
        String derivee = ConsultationSiemEcouteur.action(nature);

        // Assert
        assertThat(derivee).isEqualTo(action);
    }
}
