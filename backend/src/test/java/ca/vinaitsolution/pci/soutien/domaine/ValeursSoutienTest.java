package ca.vinaitsolution.pci.soutien.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ExceptionMetier;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.soutien.domaine.exception.BilletFerme;
import ca.vinaitsolution.pci.soutien.domaine.exception.BilletIntrouvable;
import ca.vinaitsolution.pci.soutien.domaine.exception.CaptureAbsente;
import ca.vinaitsolution.pci.soutien.domaine.exception.FilComplet;
import ca.vinaitsolution.pci.soutien.domaine.exception.TransitionInvalide;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Capture;
import ca.vinaitsolution.pci.soutien.domaine.valeur.CaptureChiffree;
import ca.vinaitsolution.pci.soutien.domaine.valeur.CheminEcran;
import ca.vinaitsolution.pci.soutien.domaine.valeur.DescriptionBillet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Priorite;
import ca.vinaitsolution.pci.soutien.domaine.valeur.StatutBillet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.TexteMessage;
import ca.vinaitsolution.pci.soutien.domaine.valeur.TitreBillet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.TypeCapture;
import ca.vinaitsolution.pci.soutien.doublure.SoutienFabrique;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Objets valeur du soutien (ST-68, CA-1) : bornes des textes, chemin de la page, capture reconnue par sa signature. */
class ValeursSoutienTest {

    @ParameterizedTest(name = "{0}")
    @MethodSource("textesRefuses")
    void doitRefuserUnTexteVideOuTropLongSurSonChamp(String cas, Executable creation, ErreurChamp attendue) {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(creation::execute)
                .satisfies(erreur -> assertThat(erreur.erreurs()).containsExactly(attendue));
    }

    static Stream<Arguments> textesRefuses() {
        return Stream.of(
                Arguments.of("titre absent", (Executable) () -> new TitreBillet(null), new ErreurChamp("titre", "soutien.titre-requis")),
                Arguments.of("titre trop long", (Executable) () -> new TitreBillet("t".repeat(121)),
                        new ErreurChamp("titre", "soutien.titre-trop-long")),
                Arguments.of("description blanche", (Executable) () -> new DescriptionBillet("  "),
                        new ErreurChamp("description", "soutien.description-requise")),
                Arguments.of("description trop longue", (Executable) () -> new DescriptionBillet("d".repeat(4001)),
                        new ErreurChamp("description", "soutien.description-trop-longue")),
                Arguments.of("message absent", (Executable) () -> new TexteMessage(null), new ErreurChamp("texte", "soutien.texte-requis")),
                Arguments.of("message trop long", (Executable) () -> new TexteMessage("m".repeat(4001)),
                        new ErreurChamp("texte", "soutien.texte-trop-long")));
    }

    @Test
    void doitConserverUnTexteRogneSansLeMontrerDansUnJournal() {
        // Act
        TitreBillet titre = new TitreBillet("  Diagnostic du patient X  ");

        // Assert
        assertThat(titre.valeur()).isEqualTo("Diagnostic du patient X");
        assertThat(titre.toString()).doesNotContain("patient");
        assertThat(new DescriptionBillet("Détail sensible").toString()).doesNotContain("sensible");
        assertThat(new TexteMessage("Réponse sensible").toString()).doesNotContain("sensible");
    }

    @ParameterizedTest(name = "« {0} »")
    @NullAndEmptySource
    @ValueSource(strings = {"surveillance/cas", "/cas?nam=ABC", "/cas#detail"})
    void doitRefuserUnCheminDePageQuiNEstPasUnCheminAbsoluNu(String chemin) {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new CheminEcran(chemin))
                .satisfies(erreur -> assertThat(erreur.erreurs()).containsExactly(new ErreurChamp("ecran", "soutien.ecran-invalide")));
    }

    @Test
    void doitAccepterUnCheminAbsoluJusquALaLongueurMaximale() {
        // Act
        CheminEcran chemin = new CheminEcran("/" + "a".repeat(CheminEcran.LONGUEUR_MAXIMALE - 1));

        // Assert
        assertThat(chemin.valeur()).hasSize(CheminEcran.LONGUEUR_MAXIMALE);
    }

    @Test
    void doitRefuserUnCheminTropLong() {
        // Arrange
        String chemin = "/" + "a".repeat(CheminEcran.LONGUEUR_MAXIMALE);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new CheminEcran(chemin));
    }

    @Test
    void doitReconnaitreUnePngEtUnJpegParLeurSignature() {
        // Act
        Capture png = new Capture(SoutienFabrique.PNG, TypeCapture.PNG);

        // Assert
        assertThat(png.octets()).isEqualTo(SoutienFabrique.PNG);
        assertThat(new Capture(SoutienFabrique.JPEG, TypeCapture.JPEG).type().media()).isEqualTo("image/jpeg");
        assertThat(TypeCapture.duMedia("image/png")).contains(TypeCapture.PNG);
        assertThat(TypeCapture.duMedia("image/gif")).isEmpty();
    }

    @Test
    void doitRefuserUneImageDontLaSignatureNeCorrespondPasAuTypeAnnonce() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new Capture(SoutienFabrique.JPEG, TypeCapture.PNG))
                .satisfies(erreur -> assertThat(erreur.erreurs()).containsExactly(
                        new ErreurChamp("capture", "soutien.capture-invalide")));
    }

    @Test
    void doitRefuserUnePngAnnonceeCommeJpeg() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new Capture(SoutienFabrique.PNG, TypeCapture.JPEG));
    }

    @Test
    void doitDistinguerDeuxCapturesDeMemeTypeParLeursOctets() {
        // Arrange
        byte[] autre = Arrays.copyOf(SoutienFabrique.PNG, SoutienFabrique.PNG.length + 1);

        // Act
        Capture capture = new Capture(autre, TypeCapture.PNG);

        // Assert
        assertThat(capture).isNotEqualTo(new Capture(SoutienFabrique.PNG, TypeCapture.PNG));
    }

    @Test
    void doitRefuserUneImagePlusCourteQueSaSignature() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new Capture(new byte[] {(byte) 0xFF}, TypeCapture.JPEG));
    }

    @Test
    void doitRefuserUneCaptureDePlusDeTroisMio() {
        // Arrange
        byte[] grande = Arrays.copyOf(SoutienFabrique.PNG, Capture.TAILLE_MAXIMALE + 1);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new Capture(grande, TypeCapture.PNG))
                .satisfies(erreur -> assertThat(erreur.erreurs()).containsExactly(
                        new ErreurChamp("capture", "soutien.capture-trop-grande")));
    }

    @Test
    void doitCopierLesOctetsDUneCaptureEtNeJamaisLesMontrer() {
        // Arrange
        byte[] octets = SoutienFabrique.PNG.clone();
        Capture capture = new Capture(octets, TypeCapture.PNG);
        CaptureChiffree chiffree = new CaptureChiffree(octets, TypeCapture.PNG);

        // Act
        octets[9] = 42;

        // Assert
        assertThat(capture.octets()).isEqualTo(SoutienFabrique.PNG);
        assertThat(chiffree.contenu()).isEqualTo(SoutienFabrique.PNG);
        assertThat(capture).isEqualTo(new Capture(SoutienFabrique.PNG, TypeCapture.PNG)).isNotEqualTo("autre")
                .isNotEqualTo(new Capture(SoutienFabrique.JPEG, TypeCapture.JPEG))
                .hasSameHashCodeAs(new Capture(SoutienFabrique.PNG, TypeCapture.PNG));
        assertThat(capture.toString()).isEqualTo("Capture[PNG, 11 octets]");
        assertThat(chiffree.toString()).isEqualTo("CaptureChiffree[PNG]");
        assertThat(chiffree.type()).isEqualTo(TypeCapture.PNG);
    }

    @Test
    void doitDistinguerLesStatutsOuvertsEtLesDelaisDeLAnnexeCinq() {
        // Act
        boolean resoluOuvert = StatutBillet.RESOLU.estOuvert();

        // Assert
        assertThat(resoluOuvert).isFalse();
        assertThat(StatutBillet.FERME.estOuvert()).isFalse();
        assertThat(StatutBillet.EN_ATTENTE_DEMANDEUR.estOuvert()).isTrue();
        assertThat(Priorite.P4.priseEnCharge().quantite()).isEqualTo(5);
        assertThat(Priorite.P4.resolution().quantite()).isEqualTo(10);
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("exceptions")
    void doitPorterUnCodeStable(ExceptionMetier exception, String code) {
        // Act
        String lu = exception.code();

        // Assert
        assertThat(lu).isEqualTo(code);
    }

    static Stream<Arguments> exceptions() {
        return Stream.of(Arguments.of(new BilletIntrouvable(), "soutien.billet-introuvable"),
                Arguments.of(new BilletFerme(), "soutien.billet-ferme"),
                Arguments.of(new TransitionInvalide(), "soutien.transition-invalide"),
                Arguments.of(new CaptureAbsente(), "soutien.capture-absente"),
                Arguments.of(new FilComplet(), "soutien.fil-complet"));
    }
}
