package ca.vinaitsolution.pci.soutien.api.mappeur;

import ca.vinaitsolution.pci.soutien.api.dto.SignalementDemande;
import ca.vinaitsolution.pci.soutien.application.commande.SignalerBilletCommande;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SoutienMappeurTest {

    @Test
    void doitTraiterUneCaptureBlancheCommeUnSignalementSansCapture() {
        // Arrange
        SignalementDemande demande = new SignalementDemande("Écran figé", "La liste ne se charge plus", "HAUTE", "/patients", "   ",
                "image/png", true, false);

        // Act
        SignalerBilletCommande.Saisie saisie = SoutienMappeur.saisie(demande);

        // Assert
        assertThat(saisie.capture()).isEmpty();
    }
}
