package ca.vinaitsolution.pci.analytique.infrastructure.export.pdf;

import org.apache.pdfbox.cos.COSArray;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.documentinterchange.logicalstructure.PDParentTreeValue;
import org.apache.pdfbox.pdmodel.documentinterchange.logicalstructure.PDStructureElement;
import org.apache.pdfbox.pdmodel.documentinterchange.markedcontent.PDPropertyList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Balisage PDF/UA (ADR 0028) : version, pages déclarées, MCID rattachés à leur élément et arbre parent complet. */
class StructurePdfTest {

    private PDDocument pdf;
    private StructurePdf structure;

    @BeforeEach
    void preparer() throws IOException {
        pdf = new PDDocument();
        structure = StructurePdf.preparer(pdf, "Cas", "fr-CA");
    }

    @AfterEach
    void fermer() throws IOException {
        pdf.close();
    }

    private PDPage page() {
        PDPage page = new PDPage();
        pdf.addPage(page);
        structure.declarer(page);
        return page;
    }

    private static List<Integer> tailles(Map<Integer, ?> valeurs) {
        return valeurs.values().stream().map(PDParentTreeValue.class::cast)
                .map(valeur -> ((COSArray) valeur.getCOSObject()).size()).toList();
    }

    @Test
    void doitDeclarerUnDocumentPdf17() {
        // Act
        float version = pdf.getVersion();

        // Assert
        assertThat(version).isEqualTo(1.7f);
    }

    @Test
    void doitNumeroterLesPagesDansLArbreParent() {
        // Act
        List<PDPage> pages = List.of(page(), page());

        // Assert
        assertThat(pages).extracting(PDPage::getStructParents).containsExactly(0, 1);
    }

    @Test
    void doitRattacherChaqueContenuMarqueASonElementEtASaPage() {
        // Arrange
        PDPage premiere = page();
        PDStructureElement titre = StructurePdf.enfant(structure.document(), "H1");
        PDStructureElement paragraphe = StructurePdf.enfant(structure.document(), "P");

        // Act
        List<Integer> mcid = List.of(structure.marquer(titre), structure.marquer(paragraphe));

        // Assert
        assertThat(mcid).containsExactly(0, 1);
        assertThat(paragraphe.getPage().getCOSObject()).isSameAs(premiere.getCOSObject());
        assertThat(paragraphe.getKids()).containsExactly(1);
    }

    @Test
    void doitRecommencerLesMcidAChaquePage() {
        // Arrange
        page();
        structure.marquer(StructurePdf.enfant(structure.document(), "P"));
        page();

        // Act
        int mcid = structure.marquer(StructurePdf.enfant(structure.document(), "P"));

        // Assert
        assertThat(mcid).isZero();
    }

    @Test
    void doitConsignerLesElementsDeChaquePageDansLArbreParent() throws IOException {
        // Arrange
        page();
        structure.marquer(StructurePdf.enfant(structure.document(), "H1"));
        structure.marquer(StructurePdf.enfant(structure.document(), "P"));
        page();
        structure.marquer(StructurePdf.enfant(structure.document(), "P"));

        // Act
        structure.achever();

        // Assert
        Map<Integer, ?> valeurs = pdf.getDocumentCatalog().getStructureTreeRoot().getParentTree().getNumbers();
        assertThat(valeurs).containsOnlyKeys(0, 1);
        assertThat(tailles(valeurs)).containsExactly(2, 1);
    }

    @Test
    void doitTyperLArtefactDePagination() {
        // Act
        PDPropertyList proprietes = StructurePdf.artefact("Pagination");

        // Assert
        assertThat(proprietes.getCOSObject().getNameAsString(COSName.TYPE)).isEqualTo("Pagination");
    }
}
