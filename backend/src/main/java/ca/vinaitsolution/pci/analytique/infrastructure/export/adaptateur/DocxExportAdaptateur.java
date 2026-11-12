package ca.vinaitsolution.pci.analytique.infrastructure.export.adaptateur;

import ca.vinaitsolution.pci.analytique.application.port.FormatExport;
import ca.vinaitsolution.pci.analytique.application.vue.TableauExportVue;
import ca.vinaitsolution.pci.analytique.domaine.valeur.FormatFichier;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.stereotype.Component;

import java.util.List;

/** Document Word (règle 3, EF-009) : titre en gras puis un tableau (en-têtes, lignes). */
@Component
public class DocxExportAdaptateur implements FormatExport {

    private final TraductionExportAdaptateur traduction;

    public DocxExportAdaptateur(TraductionExportAdaptateur traduction) {
        this.traduction = traduction;
    }

    @Override
    public FormatFichier format() {
        return FormatFichier.DOCX;
    }

    @Override
    public byte[] produire(TableauExportVue tableau) {
        return EcritureOfficeAdaptateur.octets(sortie -> {
            try (XWPFDocument document = new XWPFDocument()) {
                XWPFRun titre = document.createParagraph().createRun();
                titre.setBold(true);
                titre.setText(traduction.titre(tableau));
                List<String> entetes = traduction.entetes(tableau);
                XWPFTable table = document.createTable(tableau.lignes().size() + 1, entetes.size());
                ecrire(table.getRow(0), entetes);
                for (int rang = 0; rang < tableau.lignes().size(); rang++) {
                    ecrire(table.getRow(rang + 1), tableau.lignes().get(rang));
                }
                document.write(sortie);
            }
        });
    }

    private static void ecrire(XWPFTableRow ligne, List<String> cellules) {
        for (int colonne = 0; colonne < cellules.size(); colonne++) {
            ligne.getCell(colonne).setText(cellules.get(colonne));
        }
    }
}
