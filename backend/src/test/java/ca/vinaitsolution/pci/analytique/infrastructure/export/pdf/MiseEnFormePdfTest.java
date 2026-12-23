package ca.vinaitsolution.pci.analytique.infrastructure.export.pdf;

import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.function.ToDoubleFunction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

/** Mise en forme du PDF (ADR 0028) : coupure des lignes, largeur des colonnes, métadonnées, mesure du texte. */
class MiseEnFormePdfTest {

    /** Un caractère = un point : les largeurs se lisent directement. */
    private static final ToDoubleFunction<String> UN_POINT_PAR_CARACTERE = String::length;

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
        "Freightliner Cascadia 2022|12|Freightliner;Cascadia;2022",
        "T-104|10|T-104",
        "1FUJGLDR3CLBP8834|8|1FUJGLDR;3CLBP883;4",
        "Kenworth 1FUJGLDR3CLBP8834|8|Kenworth;1FUJGLDR;3CLBP883;4",
        "a b c|5|a b c"
    })
    void leTexteEstCoupeAuMotPuisAuCaractere(String texte, double largeur, String attendues) {
        // Act
        List<String> lignes = Coupure.lignes(texte, largeur, UN_POINT_PAR_CARACTERE);

        // Assert
        assertThat(lignes).containsExactly(attendues.split(";"));
    }

    @Test
    void unTexteVideNeDonneAucuneLigne() {
        // Act
        List<String> lignes = Coupure.lignes("", 10, UN_POINT_PAR_CARACTERE);

        // Assert
        assertThat(lignes).isEmpty();
    }

    @Test
    void desColonnesQuiTiennentSElargissentEnProportionDeLeurBesoin() {
        // Act
        double[] largeurs = GrilleColonnes.repartir(new double[] {10, 10}, new double[] {20, 60}, 160);

        // Assert
        assertThat(largeurs).containsExactly(40, 120);
    }

    @Test
    void desColonnesTropLargesRepartissentLEspaceAuDelaDeLeurMinimum() {
        // Act
        double[] largeurs = GrilleColonnes.repartir(new double[] {20, 20}, new double[] {60, 220}, 100);

        // Assert
        assertThat(largeurs).containsExactly(30, 70);
    }

    @Test
    void desMotsTropLongsPourLaPageSontReduitsEnProportion() {
        // Act
        double[] largeurs = GrilleColonnes.repartir(new double[] {100, 300}, new double[] {100, 300}, 200);

        // Assert
        assertThat(largeurs).containsExactly(50, 150);
    }

    @Test
    void chaqueColonneRecoitAuMoinsSonPlusLongMotEtSesRetraits() {
        // Arrange
        GrilleColonnes.Mesures mesures = new GrilleColonnes.Mesures(UN_POINT_PAR_CARACTERE, UN_POINT_PAR_CARACTERE, 1);

        // Act
        double[] largeurs = GrilleColonnes.largeurs(List.of("N°", "Marque"), List.of(List.of("T-1", "Blue Bird")),
                mesures, 1_000);

        // Assert
        assertThat(largeurs[0] + largeurs[1]).isEqualTo(1_000);
        assertThat(largeurs[1]).isGreaterThan(largeurs[0]);
    }

    @Test
    void lesLargeursDecoulentDuPlusLongMotPuisDuPlusLongContenuDeChaqueColonne() {
        // Arrange
        GrilleColonnes.Mesures mesures = new GrilleColonnes.Mesures(UN_POINT_PAR_CARACTERE, UN_POINT_PAR_CARACTERE, 1);

        // Act
        double[] largeurs = GrilleColonnes.largeurs(List.of("ab cd", "x"), List.of(List.of("abc defgh", "y")), mesures, 12);

        // Assert
        assertThat(largeurs).containsExactly(9, 3);
    }

    @Test
    void lesBesoinsSontPlafonnesParMotPuisParContenu() {
        // Arrange
        GrilleColonnes.Mesures mesures = new GrilleColonnes.Mesures(UN_POINT_PAR_CARACTERE, UN_POINT_PAR_CARACTERE, 2);
        String motLong = "w".repeat(100);
        String contenuLong = "ab ".repeat(50).strip();

        // Act
        double[] largeurs = GrilleColonnes.largeurs(List.of("a", "b"), List.of(List.of(motLong, contenuLong)), mesures, 257);

        // Assert
        assertThat(largeurs).containsExactly(104, 153);
    }

    @Test
    void uneRangeeCoupeChaqueCelluleDansSaLargeurRetraitsDeduits() {
        // Arrange
        PolicesPdf polices = new PolicesPdf(new PDType1Font(Standard14Fonts.FontName.HELVETICA),
                new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD));

        // Act
        TableauMisEnForme.Rangee rangee = TableauMisEnForme.Rangee.de(List.of("mm m"), new double[] {20}, polices, false);

        // Assert
        assertThat(rangee.cellules()).containsExactly(List.of("mm", "m"));
        assertThat(rangee.hauteur()).isCloseTo(26.8f, within(0.001f));
    }

    @Test
    void lesEnTetesElargissentLeurColonne() {
        // Arrange
        PolicesPdf polices = new PolicesPdf(new PDType1Font(Standard14Fonts.FontName.HELVETICA),
                new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD));
        DocumentPdf document = new DocumentPdf("Cas", "fr-CA", List.of(), List.of("A", "Une longue en-tête"),
                List.of(List.of("x", "y")), "{0}");

        // Act
        double[] largeurs = TableauMisEnForme.de(document, polices, 1_000).largeurs();

        // Assert
        assertThat(largeurs[1]).isGreaterThan(largeurs[0]);
    }

    @Test
    void lesCellulesElargissentLeurColonne() {
        // Arrange
        PolicesPdf polices = new PolicesPdf(new PDType1Font(Standard14Fonts.FontName.HELVETICA),
                new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD));
        DocumentPdf document = new DocumentPdf("Cas", "fr-CA", List.of(), List.of("A", "B"),
                List.of(List.of("x", "un contenu bien plus long")), "{0}");

        // Act
        double[] largeurs = TableauMisEnForme.de(document, polices, 1_000).largeurs();

        // Assert
        assertThat(largeurs[1]).isGreaterThan(largeurs[0]);
    }

    @Test
    void lesMetadonneesEchappentLeTitre() {
        // Act
        String xmp = MetadonneesXmp.pour("Unités <A & B> \"C\"", "fr-CA");

        // Assert
        assertThat(xmp).contains("Unités &lt;A &amp; B&gt; &quot;C&quot;").contains("<rdf:li>fr-CA</rdf:li>");
    }

    @Test
    void uneMesureImpossibleEstSignaleeSansErreurVerifiee() {
        // Arrange
        PDType1Font illisible = new PDType1Font(Standard14Fonts.FontName.HELVETICA) {
            @Override
            public float getStringWidth(String texte) throws IOException {
                throw new IOException("police illisible");
            }
        };
        PolicesPdf polices = new PolicesPdf(illisible, illisible);

        // Act & Assert
        assertThatThrownBy(() -> polices.largeur("T-1", false, 8)).isInstanceOf(UncheckedIOException.class);
    }

    @Test
    void unCaractereQueLaPoliceNeSaitPasEncoderEstRemplace() {
        // Arrange
        PolicesPdf polices = new PolicesPdf(new PDType1Font(Standard14Fonts.FontName.HELVETICA),
                new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD));

        // Act
        String texte = polices.affichable("  Camion\u0007  一 ");

        // Assert
        assertThat(texte).isEqualTo("Camion ?");
    }

    @Test
    void unDocumentSansColonneEstRefuse() {
        // Act & Assert
        assertThatThrownBy(() -> new DocumentPdf("Cas", "fr-CA", List.of(), List.of(), List.of(), "Page {0} de {1}"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void uneLigneQuiNAPasAutantDeCellulesQueDEnTetesEstRefusee() {
        // Act & Assert
        assertThatThrownBy(() -> new DocumentPdf("Cas", "fr-CA", List.of(), List.of("Début", "État"), List.of(List.of("2026-03-01")),
                "Page {0} de {1}")).isInstanceOf(IllegalArgumentException.class);
    }
}
