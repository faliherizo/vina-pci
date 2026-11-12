package ca.vinaitsolution.pci.analytique.infrastructure.export.adaptateur;

import ca.vinaitsolution.pci.analytique.application.port.FormatExport;
import ca.vinaitsolution.pci.analytique.application.vue.TableauExportVue;
import ca.vinaitsolution.pci.analytique.domaine.valeur.FormatFichier;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xslf.usermodel.XSLFTable;
import org.apache.poi.xslf.usermodel.XSLFTableRow;
import org.apache.poi.xslf.usermodel.XSLFTextBox;
import org.springframework.stereotype.Component;

import java.awt.geom.Rectangle2D;
import java.util.List;

/**
 * Présentation PowerPoint (règle 3, EF-009) : une diapositive par tranche de {@value #LIGNES_PAR_DIAPOSITIVE} lignes, chacune avec le
 * titre et les en-têtes ; une diapositive au moins, même sans ligne.
 */
@Component
public class PptxExportAdaptateur implements FormatExport {

    static final int LIGNES_PAR_DIAPOSITIVE = 12;

    private final TraductionExportAdaptateur traduction;

    public PptxExportAdaptateur(TraductionExportAdaptateur traduction) {
        this.traduction = traduction;
    }

    @Override
    public FormatFichier format() {
        return FormatFichier.PPTX;
    }

    @Override
    public byte[] produire(TableauExportVue tableau) {
        return EcritureOfficeAdaptateur.octets(sortie -> {
            try (XMLSlideShow presentation = new XMLSlideShow()) {
                List<List<String>> lignes = tableau.lignes();
                int tranches = Math.max(1, (lignes.size() + LIGNES_PAR_DIAPOSITIVE - 1) / LIGNES_PAR_DIAPOSITIVE);
                for (int tranche = 0; tranche < tranches; tranche++) {
                    diapositive(presentation.createSlide(), tableau, lignes.subList(tranche * LIGNES_PAR_DIAPOSITIVE,
                            Math.min(lignes.size(), (tranche + 1) * LIGNES_PAR_DIAPOSITIVE)));
                }
                presentation.write(sortie);
            }
        });
    }

    private void diapositive(XSLFSlide diapositive, TableauExportVue tableau, List<List<String>> lignes) {
        XSLFTextBox titre = diapositive.createTextBox();
        titre.setAnchor(new Rectangle2D.Double(30, 20, 660, 40));
        titre.setText(traduction.titre(tableau));
        XSLFTable table = diapositive.createTable();
        table.setAnchor(new Rectangle2D.Double(30, 70, 660, 400));
        ecrire(table.addRow(), traduction.entetes(tableau));
        lignes.forEach(ligne -> ecrire(table.addRow(), ligne));
    }

    private static void ecrire(XSLFTableRow ligne, List<String> cellules) {
        cellules.forEach(cellule -> ligne.addCell().setText(cellule));
    }
}
