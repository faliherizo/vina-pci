package ca.vinaitsolution.pci.audit.infrastructure.evenement;

import ca.vinaitsolution.pci.audit.domaine.evenement.ConsultationConsignee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.journal.JournalSiem;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.JournalCapture;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** ST-40, R-3 : le fait n'est annoncé au SIEM qu'une fois sa transaction validée ; annulée, rien n'est annoncé. */
class ConsultationSiemTransactionTest extends IntegrationPostgres {

    private final ConsultationConsignee fait = new ConsultationConsignee(new LocataireId(UUID.randomUUID()), "sujet-1",
            "EXPORT_NOMINATIF", UUID.randomUUID());

    @Autowired
    private ApplicationEventPublisher evenements;

    @Autowired
    private TransactionTemplate transaction;

    @Test
    void doitAnnoncerLeFaitApresLaValidation() {
        // Arrange
        JournalCapture capture = JournalCapture.de(JournalSiem.class);

        // Act
        transaction.executeWithoutResult(etat -> evenements.publishEvent(fait));

        // Assert
        capture.close();
        assertThat(capture.lignes()).singleElement().extracting(JournalCapture::champs)
                .satisfies(champs -> assertThat(champs).containsEntry("event.action", "export-nominatif"));
    }

    @Test
    void doitTaireUnFaitDontLaTransactionEstAnnulee() {
        // Arrange
        JournalCapture capture = JournalCapture.de(JournalSiem.class);

        // Act
        transaction.executeWithoutResult(etat -> {
            evenements.publishEvent(fait);
            etat.setRollbackOnly();
        });

        // Assert
        capture.close();
        assertThat(capture.lignes()).isEmpty();
    }
}
