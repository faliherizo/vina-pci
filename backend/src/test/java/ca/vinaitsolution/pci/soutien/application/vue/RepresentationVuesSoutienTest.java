package ca.vinaitsolution.pci.soutien.application.vue;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Vues du soutien : représentation textuelle sans contenu du billet, empreinte de la capture conforme à son contenu. */
class RepresentationVuesSoutienTest {

    @Test
    void doitResumerLeBilletSansSonContenu() {
        // Act
        String resultat = new ResumeBilletVue(UUID.fromString("00000000-0000-4000-8000-000000000001"), UUID.fromString("00000000-0000-4000-8000-000000000001"), "titre", "P2", "NOUVEAU", Instant.EPOCH, Instant.EPOCH,
                false, Optional.empty()).toString();

        // Assert
        assertThat(resultat).isEqualTo("ResumeBilletVue[00000000-0000-4000-8000-000000000001, P2, NOUVEAU]");
    }

    @Test
    void doitRepresenterLeBilletParSonResume() {
        // Arrange
        ResumeBilletVue resume = new ResumeBilletVue(UUID.fromString("00000000-0000-4000-8000-000000000001"), UUID.fromString("00000000-0000-4000-8000-000000000001"), "titre", "P2", "NOUVEAU", Instant.EPOCH, Instant.EPOCH, false,
                Optional.empty());

        // Act
        String resultat = new BilletVue(resume, "description", "ecran", "demandeur", new BilletVue.EcheancesVue(Instant.EPOCH,
                Instant.EPOCH, Optional.empty(), Optional.empty()), false, List.of(), List.of()).toString();

        // Assert
        assertThat(resultat).isEqualTo("BilletVue[" + resume + "]");
    }

    @Test
    void doitCalculerLEmpreinteDeLaCaptureSurSonTypeEtSesOctets() {
        // Act
        int resultat = new CaptureVue(new byte[] {1, 2, 3}, "image/png").hashCode();

        // Assert
        assertThat(resultat).isEqualTo(-1_487_187_060);
    }
}
