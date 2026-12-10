package ca.vinaitsolution.pci.soutien.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.soutien.application.port.ChiffrementCapture;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Capture;
import ca.vinaitsolution.pci.soutien.domaine.valeur.CaptureChiffree;
import ca.vinaitsolution.pci.soutien.domaine.valeur.TypeCapture;
import ca.vinaitsolution.pci.soutien.doublure.ChiffrementCaptureContrat;
import ca.vinaitsolution.pci.soutien.doublure.SoutienFabrique;
import ca.vinaitsolution.pci.soutien.infrastructure.chiffrement.adaptateur.ChiffrementCaptureAdaptateur;
import ca.vinaitsolution.pci.soutien.infrastructure.proprietes.ProprietesChiffrementSoutien;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Base64;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/** AES-256-GCM des captures (ADR 0060) : contrat partagé, format (vecteur, étiquette), vecteur aléatoire, clé maîtresse. */
class ChiffrementCaptureAdaptateurTest implements ChiffrementCaptureContrat {

    private static final ProprietesChiffrementSoutien CLE = new ProprietesChiffrementSoutien(
            Base64.getEncoder().encodeToString("cle-de-test-des-captures-32-oct!".getBytes()));
    private final ChiffrementCaptureAdaptateur chiffrement = new ChiffrementCaptureAdaptateur(CLE);
    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final BilletId billet = new BilletId(UUID.randomUUID());
    private final Capture capture = new Capture(SoutienFabrique.PNG, TypeCapture.PNG);

    @Override
    public ChiffrementCapture chiffrement() {
        return chiffrement;
    }

    @Test
    void doitRetrouverLaCaptureApresChiffrementSansQuElleApparaisseEnClair() {
        // Arrange
        CaptureChiffree chiffree = chiffrement.chiffrer(locataire, billet, capture);

        // Act
        Capture relue = chiffrement.dechiffrer(locataire, billet, chiffree);

        // Assert
        assertThat(relue).isEqualTo(capture);
        assertThat(chiffree.contenu()).hasSize(12 + SoutienFabrique.PNG.length + 16);
        assertThat(Arrays.copyOfRange(chiffree.contenu(), 12, 20)).isNotEqualTo(Arrays.copyOf(SoutienFabrique.PNG, 8));
    }

    @Test
    void doitTirerUnVecteurDifferentAChaqueChiffrement() {
        // Act
        CaptureChiffree premiere = chiffrement.chiffrer(locataire, billet, capture);

        // Assert
        assertThat(chiffrement.chiffrer(locataire, billet, capture).contenu()).isNotEqualTo(premiere.contenu());
    }



    @Test
    void doitRefuserUneCleMaitresseQuiNeFaitPas32Octets() {
        // Arrange
        String courte = Base64.getEncoder().encodeToString(new byte[16]);

        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new ProprietesChiffrementSoutien(courte));
    }

    @Test
    void doitTairLaCleMaitresseDansSaRepresentation() {
        // Act
        String trace = CLE.toString();

        // Assert
        assertThat(trace).doesNotContain(CLE.cleMaitresse()).contains("***");
    }

    @Test
    void doitRefuserUneCleMaitresseAbsente() {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new ProprietesChiffrementSoutien(null));
    }
}
