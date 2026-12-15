package ca.vinaitsolution.pci.transmission.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.transmission.domaine.entite.Transmission;
import ca.vinaitsolution.pci.transmission.domaine.port.TransmissionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique.MAINTENANT;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Réservation du lot échu par une base réelle (ST-70 d) : une transmission réservée par une transaction en cours est passée par une
 * autre instance de l'API, sans attente ni double distribution. Exécuté sur PostgreSQL ({@code SKIP LOCKED}) et sur SQL Server
 * ({@code READPAST}) ; la doublure en mémoire n'a pas de verrou à éprouver.
 */
public interface ReservationTransmissionsContrat {

    TransmissionRepository transmissions();

    PlatformTransactionManager transactions();

    @Test
    default void doitPasserLesTransmissionsDejaReserveesParUneAutreInstance() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Transmission premiere = TransmissionFabrique.preparee(locataire, MAINTENANT.minusSeconds(600));
        Transmission seconde = TransmissionFabrique.preparee(locataire, MAINTENANT.minusSeconds(300));
        List.of(premiere, seconde).forEach(transmissions()::ajouter);
        TransactionTemplate instance = new TransactionTemplate(transactions());

        // Act
        List<Transmission> autreInstance = instance.execute(reservation -> {
            transmissions().aDistribuer(locataire, MAINTENANT, 1);
            return CompletableFuture.supplyAsync(() -> instance.execute(autre -> transmissions().aDistribuer(locataire, MAINTENANT, 10)))
                    .join();
        });

        // Assert
        assertThat(autreInstance).extracting(transmission -> transmission.identite().id()).containsExactly(seconde.identite().id());
    }
}
