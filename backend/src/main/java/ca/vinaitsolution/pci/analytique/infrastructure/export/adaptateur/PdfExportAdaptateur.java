package ca.vinaitsolution.pci.analytique.infrastructure.export.adaptateur;

import ca.vinaitsolution.pci.analytique.application.port.FormatExport;
import ca.vinaitsolution.pci.analytique.application.vue.TableauExportVue;
import ca.vinaitsolution.pci.analytique.domaine.valeur.FormatFichier;
import ca.vinaitsolution.pci.analytique.infrastructure.export.pdf.DocumentPdf;
import ca.vinaitsolution.pci.analytique.infrastructure.export.pdf.PolicesPdf;
import ca.vinaitsolution.pci.analytique.infrastructure.export.pdf.RedactionPdf;
import ca.vinaitsolution.pci.analytique.infrastructure.export.pdf.StructurePdf;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * PDF (ST-08 bis, ADR 0028) : rapport tabulaire balisé (PDF/UA visé) avec Apache PDFBox — titre, tableau dont les en-têtes se répètent
 * à chaque page, pied « produit le … — Page n de m » en artefact ; police Noto Sans (OFL 1.1) incorporée en sous-ensemble, texte
 * extractible. Aucun renseignement personnel dans les métadonnées : le titre est celui de l'export.
 */
@Component
public class PdfExportAdaptateur implements FormatExport {

    static final String POLICE_NORMALE = "polices/NotoSans-Regular.ttf";
    static final String POLICE_GRASSE = "polices/NotoSans-Bold.ttf";
    static final String PRODUIT = "analytique.export.pdf.produit";
    static final String PAGE = "analytique.export.pdf.page";
    private static final DateTimeFormatter MOMENT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final TraductionExportAdaptateur traduction;
    private final Horloge horloge;
    private final ZoneId fuseau;
    private final Polices polices;

    /** Contenu des deux polices, lu une fois. */
    record Polices(byte[] normale, byte[] grasse) {

        Polices {
            normale = normale.clone();
            grasse = grasse.clone();
        }
    }

    @Autowired
    public PdfExportAdaptateur(TraductionExportAdaptateur traduction, Horloge horloge, @Value("${pci.fuseau-horaire}") String fuseau)
            throws IOException {
        this(traduction, horloge, ZoneId.of(fuseau), new Polices(new ClassPathResource(POLICE_NORMALE).getContentAsByteArray(),
                new ClassPathResource(POLICE_GRASSE).getContentAsByteArray()));
    }

    PdfExportAdaptateur(TraductionExportAdaptateur traduction, Horloge horloge, ZoneId fuseau, Polices polices) {
        this.traduction = traduction;
        this.horloge = horloge;
        this.fuseau = fuseau;
        this.polices = polices;
    }

    @Override
    public FormatFichier format() {
        return FormatFichier.PDF;
    }

    @Override
    public byte[] produire(TableauExportVue tableau) {
        String pied = traduction.message(PRODUIT, MOMENT.format(horloge.maintenant().atZone(fuseau))) + " — " + traduction.message(PAGE);
        DocumentPdf document = new DocumentPdf(traduction.titre(tableau), traduction.langue(), List.of(), traduction.entetes(tableau),
                tableau.lignes(), pied);
        try (PDDocument pdf = new PDDocument()) {
            PolicesPdf integrees = PolicesPdf.charger(pdf, polices.normale(), polices.grasse());
            StructurePdf structure = StructurePdf.preparer(pdf, document.titre(), document.langue());
            new RedactionPdf(pdf, integrees, structure).rediger(document);
            structure.achever();
            ByteArrayOutputStream sortie = new ByteArrayOutputStream();
            pdf.save(sortie);
            return sortie.toByteArray();
        } catch (IOException erreur) {
            throw new UncheckedIOException("Mise en page PDF impossible", erreur);
        }
    }
}
