package ca.vinaitsolution.pci.transmission.infrastructure.sqlserver;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.transmission.application.port.TransmissionLecture;
import ca.vinaitsolution.pci.transmission.domaine.entite.Transmission;
import ca.vinaitsolution.pci.transmission.domaine.port.DesignationRepository;
import ca.vinaitsolution.pci.transmission.domaine.port.TransmissionRepository;
import ca.vinaitsolution.pci.transmission.doublure.ReservationTransmissionsContrat;
import ca.vinaitsolution.pci.transmission.doublure.TransmissionContrat;
import ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contrats de la boîte d'envoi, de la désignation et de la réservation du lot échu ({@code READPAST}) sur SQL Server (ST-70 d).
 */
class TransmissionSqlServerTest extends IntegrationSqlServer implements TransmissionContrat, ReservationTransmissionsContrat {

    @Autowired
    private TransmissionRepository transmissions;

    @Autowired
    private TransmissionLecture lecture;

    @Autowired
    private DesignationRepository designations;

    @Autowired
    private PlatformTransactionManager transactions;

    @Override
    public TransmissionRepository transmissions() {
        return transmissions;
    }

    @Override
    public TransmissionLecture lecture() {
        return lecture;
    }

    @Override
    public DesignationRepository designations() {
        return designations;
    }

    @Override
    public PlatformTransactionManager transactions() {
        return transactions;
    }

    /** ST-07 c : une transmission préparée avant l'ajout du patient (JSON sans « patient ») se relit sans patient. */
    @Test
    void doitRelireUneChargeAnterieureSansPatient() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        transmissions.ajouter(TransmissionFabrique.preparee(locataire, TransmissionFabrique.MAINTENANT));
        enTenant(locataire.valeur(), jdbc -> jdbc.sql("UPDATE transmission.transmission SET charge = JSON_MODIFY(charge, '$.patient', NULL) "
                + "WHERE locataire_id = ?").param(locataire.valeur()).update());

        // Act
        List<Transmission> lot = transmissions.aDistribuer(locataire, TransmissionFabrique.MAINTENANT.plusSeconds(1), 10);

        // Assert
        assertThat(lot).singleElement().satisfies(transmission -> assertThat(transmission.identite().charge().patient()).isEmpty());
    }
}
