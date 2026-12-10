package ca.vinaitsolution.pci.soutien.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.soutien.application.port.ChiffrementCapture;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Capture;
import ca.vinaitsolution.pci.soutien.domaine.valeur.CaptureChiffree;
import ca.vinaitsolution.pci.soutien.domaine.valeur.TypeCapture;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

/** Contrat du chiffrement des captures (ADR 0060), exécuté contre la doublure et contre l'adaptateur AES-GCM (LSP, erreurs comprises). */
public interface ChiffrementCaptureContrat {

    ChiffrementCapture chiffrement();

    @Test
    default void doitRetrouverLaCaptureDansSonTenantEtSonBillet() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        BilletId billet = new BilletId(UUID.randomUUID());
        Capture capture = new Capture(SoutienFabrique.JPEG, TypeCapture.JPEG);
        CaptureChiffree chiffree = chiffrement().chiffrer(locataire, billet, capture);

        // Act
        Capture relue = chiffrement().dechiffrer(locataire, billet, chiffree);

        // Assert
        assertThat(relue).isEqualTo(capture);
        assertThat(chiffree.contenu()).isNotEqualTo(SoutienFabrique.JPEG);
        assertThat(chiffree.type()).isEqualTo(TypeCapture.JPEG);
    }

    @Test
    default void doitEchouerHorsDeSonBillet() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        CaptureChiffree chiffree = chiffrement().chiffrer(locataire, new BilletId(UUID.randomUUID()),
                new Capture(SoutienFabrique.PNG, TypeCapture.PNG));
        BilletId autre = new BilletId(UUID.randomUUID());

        // Act & Assert
        assertThatIllegalStateException().isThrownBy(() -> chiffrement().dechiffrer(locataire, autre, chiffree));
    }

    @Test
    default void doitEchouerHorsDeSonTenant() {
        // Arrange
        BilletId billet = new BilletId(UUID.randomUUID());
        CaptureChiffree chiffree = chiffrement().chiffrer(new LocataireId(UUID.randomUUID()), billet,
                new Capture(SoutienFabrique.PNG, TypeCapture.PNG));
        LocataireId autre = new LocataireId(UUID.randomUUID());

        // Act & Assert
        assertThatIllegalStateException().isThrownBy(() -> chiffrement().dechiffrer(autre, billet, chiffree));
    }
}
