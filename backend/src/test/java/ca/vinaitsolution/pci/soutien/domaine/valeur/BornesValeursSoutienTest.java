package ca.vinaitsolution.pci.soutien.domaine.valeur;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

/** Bornes des textes et captures d'un billet de soutien, et représentation sans contenu. */
class BornesValeursSoutienTest {

    @Test
    void doitAccepterUnTitreDeLongueurMaximale() {
        // Act
        TitreBillet resultat = new TitreBillet("t".repeat(TitreBillet.LONGUEUR_MAXIMALE));

        // Assert
        assertThat(resultat).hasToString("TitreBillet[" + TitreBillet.LONGUEUR_MAXIMALE + " caractères]");
    }

    @Test
    void doitAccepterUnTexteDeLongueurMaximale() {
        // Act
        TexteMessage resultat = new TexteMessage("t".repeat(TexteMessage.LONGUEUR_MAXIMALE));

        // Assert
        assertThat(resultat).hasToString("TexteMessage[" + TexteMessage.LONGUEUR_MAXIMALE + " caractères]");
    }

    @Test
    void doitAccepterUneDescriptionDeLongueurMaximale() {
        // Act
        DescriptionBillet resultat = new DescriptionBillet("t".repeat(DescriptionBillet.LONGUEUR_MAXIMALE));

        // Assert
        assertThat(resultat).hasToString("DescriptionBillet[" + DescriptionBillet.LONGUEUR_MAXIMALE + " caractères]");
    }

    @Test
    void doitAccepterUnCheminDeLongueurMaximale() {
        // Act
        CheminEcran resultat = new CheminEcran("/" + "e".repeat(CheminEcran.LONGUEUR_MAXIMALE - 1));

        // Assert
        assertThat(resultat).extracting(chemin -> chemin.valeur().length()).isEqualTo(CheminEcran.LONGUEUR_MAXIMALE);
    }

    @Test
    void doitReconnaitreDesOctetsReduitsALaSignature() {
        // Act
        boolean resultat = TypeCapture.JPEG.reconnait(new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF});

        // Assert
        assertThat(resultat).isTrue();
    }

    @Test
    void doitAccepterUneCaptureDeTailleMaximale() {
        // Arrange
        byte[] octets = Arrays.copyOf(new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF}, Capture.TAILLE_MAXIMALE);

        // Act
        Capture resultat = new Capture(octets, TypeCapture.JPEG);

        // Assert
        assertThat(resultat).extracting(capture -> capture.octets().length).isEqualTo(Capture.TAILLE_MAXIMALE);
    }

    @Test
    void doitCombinerTypeEtOctetsDansLEmpreinte() {
        // Arrange
        byte[] octets = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1};

        // Act
        int resultat = new Capture(octets, TypeCapture.JPEG).hashCode();

        // Assert
        assertThat(resultat).isEqualTo(31 * TypeCapture.JPEG.hashCode() + Arrays.hashCode(octets));
    }
}
