package ca.vinaitsolution.pci.analytique.infrastructure.export.adaptateur;

import ca.vinaitsolution.pci.analytique.application.vue.TableauExportVue;
import ca.vinaitsolution.pci.analytique.domaine.valeur.FormatFichier;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.StaticMessageSource;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Export PDF (ST-08 bis, ADR 0028) relu avec PDFBox : document balisé (PDF/UA visé), langue de la requête, titre affiché et XMP,
 * structure {@code Document/H1/Table/TR/TH|TD}, en-têtes répétés en artefact, pied « produit le … — Page n de m », texte extractible
 * avec ses accents (CA-1 à CA-4), orientation selon le nombre de colonnes (H-1).
 */
class PdfExportAdaptateurTest {

    private static final List<String> ENTETES = List.of("colonne.debut", "colonne.programme", "colonne.etat");
    private static final Horloge HORLOGE = new Horloge() {
        @Override
        public Instant maintenant() {
            return Instant.parse("2026-11-20T15:30:00Z");
        }

        @Override
        public LocalDate aujourdhui() {
            return LocalDate.of(2026, 11, 20);
        }
    };

    private PdfExportAdaptateur adaptateur;

    @BeforeEach
    void preparer() throws IOException {
        adaptateur = new PdfExportAdaptateur(new TraductionExportAdaptateur(messages()), HORLOGE, "America/Toronto");
        LocaleContextHolder.setLocale(Locale.CANADA_FRENCH);
    }

    @AfterEach
    void retablirLaLangue() {
        LocaleContextHolder.resetLocaleContext();
    }

    private static List<List<String>> lignes(int nombre) {
        return IntStream.rangeClosed(1, nombre)
                .mapToObj(rang -> List.of("2026-03-" + String.format("%02d", rang % 28 + 1), "Clostridioides difficile — éclosion", "Confirmé"))
                .toList();
    }

    private PdfLu produire(List<String> entetes, List<List<String>> lignes) {
        return PdfLu.lire(adaptateur.produire(new TableauExportVue("titre.cas", entetes, lignes)));
    }

    @Test
    void doitAnnoncerLeFormatPdf() {
        // Act
        FormatFichier format = adaptateur.format();

        // Assert
        assertThat(format).isEqualTo(FormatFichier.PDF);
    }

    @Test
    void doitProduireUnDocumentMarqueAvecSonArbreParent() {
        // Act
        PdfLu pdf = produire(ENTETES, lignes(2));

        // Assert
        assertThat(pdf.estMarque()).isTrue();
        assertThat(pdf.aUnArbreParent()).isTrue();
        assertThat(pdf.cleSuivante()).isEqualTo(pdf.pages());
        assertThat(pdf.policesIntegrees()).isTrue();
        assertThat(pdf.aDuContenuActif()).isFalse();
    }

    @Test
    void doitPorterLaLangueEtLeTitreTraduitsDansLesMetadonnees() {
        // Arrange
        LocaleContextHolder.setLocale(Locale.CANADA);

        // Act
        PdfLu pdf = produire(ENTETES, lignes(1));

        // Assert
        assertThat(pdf.langue()).isEqualTo("en-CA");
        assertThat(pdf.titre()).isEqualTo("Case list");
        assertThat(pdf.afficheLeTitre()).isTrue();
        assertThat(pdf.xmp()).contains("<rdf:li xml:lang=\"x-default\">Case list</rdf:li>", "<pdfuaid:part>1</pdfuaid:part>");
        assertThat(pdf.texte()).contains("Produced on 2026-11-20 10:30 — Page 1 of 1");
    }

    @Test
    void doitStructurerLeTitreEtLeTableauDansLOrdreDeLecture() {
        // Act
        PdfLu pdf = produire(ENTETES, lignes(2));

        // Assert
        assertThat(pdf.types()).containsExactly("Document", "H1", "Table", "TR", "TH", "TH", "TH", "TR", "TD", "TD", "TD", "TR", "TD",
                "TD", "TD");
        assertThat(pdf.porteesDesEntetes()).containsExactly("Column", "Column", "Column");
    }

    @Test
    void doitRepeterLesEnTetesEnArtefactEtPaginerUnLongExport() {
        // Act
        PdfLu pdf = produire(ENTETES, lignes(600));

        // Assert
        assertThat(pdf.pages()).isGreaterThan(1);
        assertThat(pdf.types()).filteredOn("TR"::equals).hasSize(601);
        assertThat(pdf.types()).filteredOn("TH"::equals).hasSize(3);
        assertThat(pdf.texte()).contains("Produit le 2026-11-20 10:30 — Page 2 de " + pdf.pages());
        assertThat(pdf.ordresDeTabulation()).hasSize(pdf.pages()).containsOnly("S");
    }

    @Test
    void doitRestituerLeTexteAvecSesAccents() {
        // Act
        PdfLu pdf = produire(ENTETES, lignes(1));

        // Assert
        assertThat(pdf.texte()).contains("Liste des cas", "Début", "Programme", "Clostridioides difficile — éclosion", "Confirmé");
    }

    @Test
    void doitPasserEnPaysageAuDelaDeCinqColonnes() {
        // Act
        byte[] large = adaptateur.produire(new TableauExportVue("titre.cas", List.of("a", "b", "c", "d", "e", "f"),
                List.of(List.of("1", "2", "3", "4", "5", "6"))));

        // Assert
        assertThat(PdfLu.largeurPremierePage(large)).isGreaterThan(PdfLu.hauteurPremierePage(large));
        assertThat(PdfLu.largeurPremierePage(adaptateur.produire(new TableauExportVue("titre.cas", ENTETES, List.of()))))
                .isLessThan(PdfLu.hauteurPremierePage(adaptateur.produire(new TableauExportVue("titre.cas", ENTETES, List.of()))));
    }

    @Test
    void doitGarderLeTitreEtLesEnTetesDUnExportVide() {
        // Act
        PdfLu pdf = produire(ENTETES, List.of());

        // Assert
        assertThat(pdf.types()).containsExactly("Document", "H1", "Table", "TR", "TH", "TH", "TH");
    }

    @Test
    void doitRendreNonVerifieeUnePoliceIllisible() {
        // Arrange
        PdfExportAdaptateur illisible = new PdfExportAdaptateur(new TraductionExportAdaptateur(messages()), HORLOGE,
                ZoneId.of("America/Toronto"), new PdfExportAdaptateur.Polices(new byte[] {1, 2, 3}, new byte[] {1, 2, 3}));
        TableauExportVue tableau = new TableauExportVue("titre.cas", ENTETES, List.of());

        // Act & Assert
        assertThatExceptionOfType(UncheckedIOException.class).isThrownBy(() -> illisible.produire(tableau));
    }

    private static StaticMessageSource messages() {
        StaticMessageSource messages = new StaticMessageSource();
        messages.addMessage("titre.cas", Locale.CANADA_FRENCH, "Liste des cas");
        messages.addMessage("colonne.debut", Locale.CANADA_FRENCH, "Début");
        messages.addMessage("colonne.programme", Locale.CANADA_FRENCH, "Programme");
        messages.addMessage("colonne.etat", Locale.CANADA_FRENCH, "État");
        messages.addMessage(PdfExportAdaptateur.PRODUIT, Locale.CANADA_FRENCH, "Produit le {0}");
        messages.addMessage(PdfExportAdaptateur.PAGE, Locale.CANADA_FRENCH, "Page {0} de {1}");
        messages.addMessage("titre.cas", Locale.CANADA, "Case list");
        messages.addMessage(PdfExportAdaptateur.PRODUIT, Locale.CANADA, "Produced on {0}");
        messages.addMessage(PdfExportAdaptateur.PAGE, Locale.CANADA, "Page {0} of {1}");
        return messages;
    }
}
