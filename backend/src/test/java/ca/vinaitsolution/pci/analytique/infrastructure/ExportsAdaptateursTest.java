package ca.vinaitsolution.pci.analytique.infrastructure;

import ca.vinaitsolution.pci.analytique.application.vue.TableauExportVue;
import ca.vinaitsolution.pci.analytique.domaine.valeur.FormatFichier;
import ca.vinaitsolution.pci.analytique.infrastructure.export.adaptateur.CsvExportAdaptateur;
import ca.vinaitsolution.pci.analytique.infrastructure.export.adaptateur.DocxExportAdaptateur;
import ca.vinaitsolution.pci.analytique.infrastructure.export.adaptateur.EcritureOfficeAdaptateur;
import ca.vinaitsolution.pci.analytique.infrastructure.export.adaptateur.PptxExportAdaptateur;
import ca.vinaitsolution.pci.analytique.infrastructure.export.adaptateur.TraductionExportAdaptateur;
import ca.vinaitsolution.pci.analytique.infrastructure.export.adaptateur.XlsxExportAdaptateur;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xslf.usermodel.XSLFTable;
import org.apache.poi.xslf.usermodel.XSLFTableCell;
import org.apache.poi.xslf.usermodel.XSLFTextBox;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.StaticMessageSource;

import java.awt.geom.Rectangle2D;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Stratégies d'export (ST-08, règle 3) : contenu relu dans chaque format, en-têtes traduits, injection de formule neutralisée. */
class ExportsAdaptateursTest {

    private static final TableauExportVue TABLEAU = new TableauExportVue("titre.cas", List.of("colonne.debut", "colonne.patient"),
            List.of(List.of("2026-03-02", "P-0A1B2C3D"), List.of("=HYPERLINK(\"x\")", "\"Lucie\"")));

    private final TraductionExportAdaptateur traduction = new TraductionExportAdaptateur(messages());

    @AfterEach
    void retablirLaLangue() {
        LocaleContextHolder.resetLocaleContext();
    }

    @Test
    void doitProduireUnCsvExcelSansFormuleExecutable() {
        // Arrange
        LocaleContextHolder.setLocale(Locale.CANADA_FRENCH);

        // Act
        byte[] contenu = new CsvExportAdaptateur(traduction).produire(TABLEAU);

        // Assert
        assertThat(new String(contenu, StandardCharsets.UTF_8)).isEqualTo("﻿\"Début\";\"Patient\"\r\n\"2026-03-02\";\"P-0A1B2C3D\"\r\n"
                + "\"'=HYPERLINK(\"\"x\"\")\";\"\"\"Lucie\"\"\"\r\n");
    }

    @Test
    void doitNeutraliserChaqueCaractereDeFormuleEtGarderLesCellulesVides() {
        // Arrange
        TableauExportVue tableau = new TableauExportVue("titre.cas", List.of("absent"), List.of(List.of("+1"), List.of("-1"), List.of("@a"),
                List.of("\t=1"), List.of("")));

        // Act
        byte[] contenu = new CsvExportAdaptateur(traduction).produire(tableau);

        // Assert
        assertThat(new String(contenu, StandardCharsets.UTF_8)).isEqualTo("﻿\"absent\"\r\n\"'+1\"\r\n\"'-1\"\r\n\"'@a\"\r\n\"'\t=1\"\r\n\"\"\r\n");
    }

    @Test
    void doitProduireUnClasseurDontToutesLesCellulesSontDuTexte() throws IOException {
        // Arrange
        LocaleContextHolder.setLocale(Locale.CANADA);

        // Act
        byte[] contenu = new XlsxExportAdaptateur(traduction).produire(TABLEAU);

        // Assert
        XSSFWorkbook classeur = new XSSFWorkbook(new ByteArrayInputStream(contenu));
        XSSFSheet feuille = classeur.getSheetAt(0);
        assertThat(classeur.getSheetName(0)).isEqualTo("Case list");
        assertThat(feuille.getRow(0).getCell(0).getStringCellValue()).isEqualTo("Start");
        assertThat(feuille.getRow(2).getCell(0).getCellType()).isEqualTo(CellType.STRING);
        assertThat(feuille.getRow(2).getCell(0).getStringCellValue()).isEqualTo("=HYPERLINK(\"x\")");
        assertThat(feuille.getLastRowNum()).isEqualTo(2);
    }

    @Test
    void doitProduireUnDocumentWordAvecTitreEtTableau() throws IOException {
        // Arrange
        LocaleContextHolder.setLocale(Locale.CANADA_FRENCH);

        // Act
        byte[] contenu = new DocxExportAdaptateur(traduction).produire(TABLEAU);

        // Assert
        XWPFDocument document = new XWPFDocument(new ByteArrayInputStream(contenu));
        assertThat(document.getParagraphs().get(0).getText()).isEqualTo("Liste des cas");
        assertThat(document.getParagraphs().get(0).getRuns().getFirst().isBold()).isTrue();
        assertThat(document.getTables().get(0).getRow(0).getCell(1).getText()).isEqualTo("Patient");
        assertThat(document.getTables().get(0).getRow(1).getCell(1).getText()).isEqualTo("P-0A1B2C3D");
        assertThat(document.getTables().get(0).getNumberOfRows()).isEqualTo(3);
    }

    @Test
    void doitRepartirLesLignesSurDesDiapositivesDeDouze() throws IOException {
        // Arrange
        TableauExportVue tableau = new TableauExportVue("titre.cas", List.of("colonne.debut"), Collections.nCopies(25, List.of("2026-03-02")));

        // Act
        byte[] contenu = new PptxExportAdaptateur(traduction).produire(tableau);

        // Assert
        XMLSlideShow presentation = new XMLSlideShow(new ByteArrayInputStream(contenu));
        assertThat(presentation.getSlides()).hasSize(3);
        assertThat(presentation.getSlides().get(2).getShapes()).filteredOn(XSLFTable.class::isInstance).singleElement()
                .satisfies(table -> assertThat(((XSLFTable) table).getNumberOfRows()).isEqualTo(2));
    }

    @Test
    void doitTenirDouzeLignesSurUneSeuleDiapositive() throws IOException {
        // Arrange
        TableauExportVue tableau = new TableauExportVue("titre.cas", List.of("colonne.debut"),
                Collections.nCopies(12, List.of("2026-03-02")));

        // Act
        byte[] contenu = new PptxExportAdaptateur(traduction).produire(tableau);

        // Assert
        assertThat(new XMLSlideShow(new ByteArrayInputStream(contenu)).getSlides()).hasSize(1);
    }

    @Test
    void doitPlacerLeTitreEtLeTableauTraduitsSurLaDiapositive() throws IOException {
        // Arrange
        LocaleContextHolder.setLocale(Locale.CANADA_FRENCH);

        // Act
        byte[] contenu = new PptxExportAdaptateur(traduction).produire(TABLEAU);

        // Assert
        XSLFSlide diapositive = new XMLSlideShow(new ByteArrayInputStream(contenu)).getSlides().getFirst();
        XSLFTextBox titre = (XSLFTextBox) diapositive.getShapes().getFirst();
        XSLFTable table = (XSLFTable) diapositive.getShapes().get(1);
        assertThat(titre.getText()).isEqualTo("Liste des cas");
        assertThat(titre.getAnchor()).isEqualTo(new Rectangle2D.Double(30, 20, 660, 40));
        assertThat(table.getAnchor()).isEqualTo(new Rectangle2D.Double(30, 70, 660, 400));
        assertThat(table.getRows()).extracting(rangee -> rangee.getCells().stream().map(XSLFTableCell::getText).toList())
                .containsExactly(List.of("Début", "Patient"), List.of("2026-03-02", "P-0A1B2C3D"),
                        List.of("=HYPERLINK(\"x\")", "\"Lucie\""));
    }

    @Test
    void doitProduireUneDiapositiveMemeSansLigne() throws IOException {
        // Act
        byte[] contenu = new PptxExportAdaptateur(traduction).produire(new TableauExportVue("titre.cas", List.of("colonne.debut"), List.of()));

        // Assert
        XMLSlideShow presentation = new XMLSlideShow(new ByteArrayInputStream(contenu));
        assertThat(presentation.getSlides()).singleElement().satisfies(diapositive ->
                assertThat(diapositive.getShapes()).filteredOn(XSLFTable.class::isInstance).hasSize(1));
    }

    @Test
    void doitAnnoncerSonFormatParStrategie() {
        // Act
        List<FormatFichier> formats = List.of(new CsvExportAdaptateur(traduction).format(), new XlsxExportAdaptateur(traduction).format(),
                new DocxExportAdaptateur(traduction).format(), new PptxExportAdaptateur(traduction).format());

        // Assert
        assertThat(formats).containsExactly(FormatFichier.CSV, FormatFichier.XLSX, FormatFichier.DOCX, FormatFichier.PPTX);
    }

    @Test
    void doitRendreNonVerifieeUneErreurDEcriture() {
        // Act & Assert
        assertThatExceptionOfType(UncheckedIOException.class).isThrownBy(() -> EcritureOfficeAdaptateur.octets(sortie -> {
            throw new IOException("disque plein");
        }));
    }

    private static StaticMessageSource messages() {
        StaticMessageSource messages = new StaticMessageSource();
        messages.addMessage("titre.cas", Locale.CANADA_FRENCH, "Liste des cas");
        messages.addMessage("colonne.debut", Locale.CANADA_FRENCH, "Début");
        messages.addMessage("colonne.patient", Locale.CANADA_FRENCH, "Patient");
        messages.addMessage("titre.cas", Locale.CANADA, "Case list");
        messages.addMessage("colonne.debut", Locale.CANADA, "Start");
        return messages;
    }
}
