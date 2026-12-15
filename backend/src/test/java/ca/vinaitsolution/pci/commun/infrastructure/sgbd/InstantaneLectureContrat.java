package ca.vinaitsolution.pci.commun.infrastructure.sgbd;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.notification.application.port.NotificationLecture;
import ca.vinaitsolution.pci.notification.domaine.port.NotificationRepository;
import ca.vinaitsolution.pci.notification.doublure.NotificationFabrique;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contrat de {@link InstantaneLecture} (ADR 0016, ADR 0039), exécuté contre l'implémentation de chaque moteur : une écriture validée
 * par une autre transaction après le premier accès reste invisible jusqu'à la fin de la lecture, et la lecture ne la bloque pas.
 */
public interface InstantaneLectureContrat {

    InstantaneLecture instantane();

    NotificationRepository notifications();

    NotificationLecture lecture();

    @Test
    default void doitIgnorerUneEcritureValideeApresLePremierAcces() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        notifications().ajouter(NotificationFabrique.preparee(locataire, "avant@exemple.ca", NotificationFabrique.MAINTENANT));
        List<Long> totaux = new ArrayList<>();

        // Act
        instantane().executer(() -> {
            totaux.add(total(locataire));
            CompletableFuture.runAsync(() -> notifications().ajouter(NotificationFabrique.preparee(locataire, "pendant@exemple.ca",
                    NotificationFabrique.MAINTENANT))).join();
            totaux.add(total(locataire));
        });

        // Assert
        assertThat(totaux).containsExactly(1L, 1L);
        assertThat(total(locataire)).isEqualTo(2L);
    }

    private long total(LocataireId locataire) {
        return lecture().lister(locataire, new Pagination(1, 20)).total();
    }
}
