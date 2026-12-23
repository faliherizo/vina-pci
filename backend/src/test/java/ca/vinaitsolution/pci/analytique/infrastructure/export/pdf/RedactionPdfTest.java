package ca.vinaitsolution.pci.analytique.infrastructure.export.pdf;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Rédaction relue opération par opération (ADR 0028) : positions du texte, contenus marqués rattachés à la structure, filets et
 * en-têtes répétés en artefact, saut de page à la limite exacte du pied, pagination alignée à droite.
 */
class RedactionPdfTest {

    private static final PDType1Font NORMALE = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    private static final PDType1Font GRASSE = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
    private static final String MOT_DE_TITRE = "M".repeat(25);
    private static final String TITRE_SUR_DEUX_LIGNES = MOT_DE_TITRE + " " + MOT_DE_TITRE;
    private static final String MOT_DE_CELLULE = "m".repeat(50);
    private static final String CELLULE_SUR_CINQ_LIGNES = String.join(" ", Collections.nCopies(5, MOT_DE_CELLULE));

    private static List<List<String>> rediger(DocumentPdf document) {
        try (PDDocument pdf = new PDDocument()) {
            StructurePdf structure = StructurePdf.preparer(pdf, document.titre(), document.langue());
            new RedactionPdf(pdf, new PolicesPdf(NORMALE, GRASSE), structure).rediger(document);
            List<List<String>> pages = new ArrayList<>();
            pdf.getPages().forEach(page -> pages.add(FluxPdf.operations(page)));
            return pages;
        } catch (IOException erreur) {
            throw new UncheckedIOException(erreur);
        }
    }

    private static float largeurDePage(DocumentPdf document) {
        try (PDDocument pdf = new PDDocument()) {
            StructurePdf structure = StructurePdf.preparer(pdf, document.titre(), document.langue());
            new RedactionPdf(pdf, new PolicesPdf(NORMALE, GRASSE), structure).rediger(document);
            PDPage premiere = pdf.getPage(0);
            return premiere.getMediaBox().getWidth();
        } catch (IOException erreur) {
            throw new UncheckedIOException(erreur);
        }
    }

    private static DocumentPdf colonnes(int nombre) {
        return new DocumentPdf("Cas", "fr-CA", List.of(), Collections.nCopies(nombre, "A"), List.of(Collections.nCopies(nombre, "x")),
                "Page {0} de {1}");
    }

    private static DocumentPdf rangeesDeCinqLignes(int nombre) {
        return new DocumentPdf(TITRE_SUR_DEUX_LIGNES, "fr-CA", List.of(), List.of("A"),
                Collections.nCopies(nombre, List.of(CELLULE_SUR_CINQ_LIGNES)), "Page {0} de {1}");
    }

    private static String pied(String texte) throws IOException {
        float largeur = NORMALE.getStringWidth(texte) / 1000 * RedactionPdf.TABLEAU;
        return (612 - RedactionPdf.MARGE - largeur) + " 36 Td";
    }

    @Test
    void doitDessinerTitrePreambuleEnTetesEtDonneesAuxPositionsAttendues() throws IOException {
        // Arrange
        DocumentPdf document = new DocumentPdf(TITRE_SUR_DEUX_LIGNES, "fr-CA", List.of("Intro"), List.of("A", "B"),
                List.of(List.of("x", "y")), "Page {0} de {1}");

        // Act
        List<List<String>> pages = rediger(document);

        // Assert
        assertThat(pages).hasSize(1);
        assertThat(pages.getFirst()).containsExactly(
                "/H1 <<MCID=0>> BDC", "BT", "/F1 16 Tf", "20.8 TL", "36 740 Td",
                "(" + MOT_DE_TITRE + ") Tj", "T*", "(" + MOT_DE_TITRE + ") Tj", "T*", "ET", "EMC",
                "/P <<MCID=1>> BDC", "BT", "/F2 10 Tf", "13 TL", "36 698.4 Td", "(Intro) Tj", "T*", "ET", "EMC",
                "/Artifact BMC", "36 673 270 16.4 re", "306 673 270 16.4 re", "0.45 G", "0.9 g", "B", "0 g", "EMC",
                "/TH <<MCID=2>> BDC", "BT", "/F1 8 Tf", "10.4 TL", "39 678.4 Td", "(A) Tj", "T*", "ET", "EMC",
                "/TH <<MCID=3>> BDC", "BT", "/F1 8 Tf", "10.4 TL", "309 678.4 Td", "(B) Tj", "T*", "ET", "EMC",
                "/Artifact BMC", "36 656.6 270 16.4 re", "306 656.6 270 16.4 re", "0.45 G", "0.9 g", "S", "0 g", "EMC",
                "/TD <<MCID=4>> BDC", "BT", "/F2 8 Tf", "10.4 TL", "39 662 Td", "(x) Tj", "T*", "ET", "EMC",
                "/TD <<MCID=5>> BDC", "BT", "/F2 8 Tf", "10.4 TL", "309 662 Td", "(y) Tj", "T*", "ET", "EMC",
                "/Artifact /Prop1 BDC", "BT", "/F2 8 Tf", pied("Page 1 de 1"), "(Page 1 de 1) Tj", "ET", "EMC");
    }

    @Test
    void doitGarderSurLaPageUneRangeeQuiAtteintExactementLePied() {
        // Act
        List<List<String>> pages = rediger(rangeesDeCinqLignes(11));

        // Assert
        assertThat(pages).hasSize(1);
    }

    @Test
    void doitRepeterLesEnTetesEnArtefactEnHautDeLaPageSuivante() throws IOException {
        // Act
        List<List<String>> pages = rediger(rangeesDeCinqLignes(12));

        // Assert
        assertThat(pages).hasSize(2);
        assertThat(pages.get(1)).startsWith(
                "/Artifact BMC", "36 739.6 540 16.4 re", "0.45 G", "0.9 g", "B", "0 g", "EMC",
                "/Artifact /Prop1 BDC", "BT", "/F1 8 Tf", "10.4 TL", "39 745 Td", "(A) Tj", "T*", "ET", "EMC",
                "/Artifact BMC", "36 681.6 540 58 re", "0.45 G", "0.9 g", "S", "0 g", "EMC",
                "/TD <<MCID=0>> BDC");
        assertThat(pages.get(1)).endsWith("/Artifact /Prop2 BDC", "BT", "/F2 8 Tf", pied("Page 2 de 2"), "(Page 2 de 2) Tj", "ET",
                "EMC");
    }

    @Test
    void doitResterEnPortraitJusquaCinqColonnes() {
        // Act
        float largeur = largeurDePage(colonnes(RedactionPdf.COLONNES_PORTRAIT));

        // Assert
        assertThat(largeur).isEqualTo(612);
    }

    @Test
    void doitPasserEnPaysageAuDelaDeCinqColonnes() {
        // Act
        float largeur = largeurDePage(colonnes(RedactionPdf.COLONNES_PORTRAIT + 1));

        // Assert
        assertThat(largeur).isEqualTo(792);
    }
}
