package ca.vinaitsolution.pci.audit.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.transmission.domaine.evenement.DonneesPatientTransmises;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** La remise des données d'un patient à SI-SPIN est consignée au journal de consultation, dans la transaction de l'envoi (ST-07 c). */
class DonneesPatientTransmisesEcouteurTest extends IntegrationPostgres {

    @Autowired
    private ApplicationEventPublisher evenements;

    @Autowired
    private TransactionTemplate transaction;

    @Test
    void doitConsignerLaTransmissionExterneDuPatient() {
        // Arrange
        UUID locataire = UUID.randomUUID();
        UUID patient = UUID.randomUUID();
        UUID transmission = UUID.randomUUID();

        // Act
        transaction.executeWithoutResult(etat -> evenements.publishEvent(new DonneesPatientTransmises(new LocataireId(locataire), patient,
                transmission, "SI_SPIN")));

        // Assert
        assertThat(proprietaire().sql("SELECT acteur, nature, patient_id::text AS patient, element_id::text AS element, motif "
                + "FROM audit.consultation_sensible WHERE locataire_id = ?").param(locataire).query().listOfRows())
                .containsExactly(Map.of("acteur", "plateforme.transmission", "nature", "TRANSMISSION_EXTERNE", "patient", patient.toString(),
                        "element", transmission.toString(), "motif", "transmission.SI_SPIN"));
    }
}
