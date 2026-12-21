package ca.vinaitsolution.pci.identite.application.vue;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

/** Masquage du jeton de la session de démonstration dans sa représentation textuelle. */
class MasquageSessionDemonstrationTest {

    @Test
    void doitMasquerLeJeton() {
        // Act
        String resultat = new SessionDemonstrationVue("jeton", Instant.EPOCH).toString();

        // Assert
        assertThat(resultat).isEqualTo("SessionDemonstrationVue[expireLe=1970-01-01T00:00:00Z]");
    }
}
