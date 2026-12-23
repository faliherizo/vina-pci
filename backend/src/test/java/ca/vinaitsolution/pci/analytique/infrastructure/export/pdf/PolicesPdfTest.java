package ca.vinaitsolution.pci.analytique.infrastructure.export.pdf;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/** Polices du PDF (ADR 0028) : choix normale/grasse, largeur mesurée par police, Noto Sans sans ligature. */
class PolicesPdfTest {

    private static final PDType1Font NORMALE = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    private static final PDType1Font GRASSE = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

    /** Police grasse qui ne sait pas encoder « é », pour un caractère présent dans la seule police normale. */
    private static final class GrasseSansAccent extends PDType1Font {

        GrasseSansAccent() {
            super(Standard14Fonts.FontName.HELVETICA_BOLD);
        }

        @Override
        protected byte[] encode(int unicode) throws IOException {
            if (unicode == 'é') {
                throw new IllegalArgumentException("absent");
            }
            return super.encode(unicode);
        }
    }

    private static byte[] noto(String fichier) {
        try (InputStream flux = PolicesPdfTest.class.getClassLoader().getResourceAsStream("polices/" + fichier)) {
            return flux.readAllBytes();
        } catch (IOException erreur) {
            throw new UncheckedIOException(erreur);
        }
    }

    private static List<Integer> octetsDuTitre(String titre) {
        try (PDDocument pdf = new PDDocument()) {
            PolicesPdf polices = PolicesPdf.charger(pdf, noto("NotoSans-Regular.ttf"), noto("NotoSans-Bold.ttf"));
            new RedactionPdf(pdf, polices, StructurePdf.preparer(pdf, titre, "fr-CA"))
                    .rediger(new DocumentPdf(titre, "fr-CA", List.of(), List.of("A"), List.of(), "{0}/{1}"));
            return FluxPdf.octetsDesTextes(pdf.getPage(0));
        } catch (IOException erreur) {
            throw new UncheckedIOException(erreur);
        }
    }

    @Test
    void doitChoisirLaPoliceGrasseOuNormale() {
        // Arrange
        PolicesPdf polices = new PolicesPdf(NORMALE, GRASSE);

        // Act
        List<Object> choisies = List.of(polices.police(true), polices.police(false));

        // Assert
        assertThat(choisies).containsExactly(GRASSE, NORMALE);
    }

    @Test
    void doitMesurerLaLargeurEnPointsSelonLeCorps() {
        // Arrange
        PolicesPdf polices = new PolicesPdf(NORMALE, GRASSE);

        // Act
        float largeur = polices.largeur("AV", false, 10);

        // Assert
        assertThat(largeur).isCloseTo(13.34f, within(0.001f));
    }

    @Test
    void doitMesurerLaGrasseAvecSesPropresLargeurs() {
        // Arrange
        PolicesPdf polices = new PolicesPdf(NORMALE, GRASSE);
        polices.largeur("m", false, 10);

        // Act
        float largeur = polices.largeur("m", true, 10);

        // Assert
        assertThat(largeur).isCloseTo(8.89f, within(0.001f));
    }

    @Test
    void doitRemplacerUnCaractereAbsentDeLaSeulePoliceGrasse() {
        // Arrange
        PolicesPdf polices = new PolicesPdf(NORMALE, new GrasseSansAccent());

        // Act
        String texte = polices.affichable("été");

        // Assert
        assertThat(texte).isEqualTo("?t?");
    }

    @Test
    void doitEcrireChaqueLettreSansLigature() {
        // Act
        List<Integer> octets = octetsDuTitre("office");

        // Assert
        assertThat(octets.getFirst()).isEqualTo(2 * "office".length());
    }
}
