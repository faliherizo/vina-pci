package ca.vinaitsolution.pci.exposition.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.port.EnregistrementActes;
import ca.vinaitsolution.pci.exposition.application.vue.ActesRecusVue;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contrat du port publié {@link EnregistrementActes} (ST-46) : le nombre rendu est celui des expositions créées ; un code sans
 * correspondance du tenant ou un acte déjà reçu n'en crée aucune. Exécuté contre la doublure du module integration et contre
 * l'adaptateur réel sur PostgreSQL (LSP).
 */
public interface EnregistrementActesContrat {

    String SOURCE = "GIC";
    String CODE = "1VA53LA";
    LocalDateTime MATIN = LocalDateTime.parse("2026-11-02T08:30");

    EnregistrementActes enregistrement();

    LocataireId locataire();

    LocataireId voisin();

    /** Le tenant traduit ce code de la source en une valeur en vigueur de son catalogue des types d'exposition. */
    void correspondance(LocataireId locataire, String code);

    @Test
    default void doitNeRienCreerPourUnCodeSansCorrespondance() {
        // Act
        int creees = enregistrement().enregistrer(locataire(), actes(UUID.randomUUID(), MATIN));

        // Assert
        assertThat(creees).isZero();
    }

    @Test
    default void doitCreerUneExpositionParActeEnCorrespondance() {
        // Arrange
        correspondance(locataire(), CODE);

        // Act
        int creees = enregistrement().enregistrer(locataire(), actes(UUID.randomUUID(), MATIN, MATIN.plusHours(2)));

        // Assert
        assertThat(creees).isEqualTo(2);
    }

    @Test
    default void doitIgnorerUnActeDejaRecu() {
        // Arrange
        correspondance(locataire(), CODE);
        UUID patient = UUID.randomUUID();
        enregistrement().enregistrer(locataire(), actes(patient, MATIN));

        // Act
        int creees = enregistrement().enregistrer(locataire(), actes(patient, MATIN));

        // Assert
        assertThat(creees).isZero();
    }

    @Test
    default void doitIgnorerLaCorrespondanceDUnAutreTenant() {
        // Arrange
        correspondance(voisin(), CODE);

        // Act
        int creees = enregistrement().enregistrer(locataire(), actes(UUID.randomUUID(), MATIN));

        // Assert
        assertThat(creees).isZero();
    }

    private static ActesRecusVue actes(UUID patient, LocalDateTime... moments) {
        return new ActesRecusVue(patient, UUID.randomUUID(), SOURCE,
                List.of(moments).stream().map(moment -> new ActesRecusVue.Acte(CODE, moment, Optional.empty())).toList());
    }
}
