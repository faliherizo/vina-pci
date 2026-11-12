package ca.vinaitsolution.pci.analytique.infrastructure.export.adaptateur;

import ca.vinaitsolution.pci.analytique.application.port.FormatExport;
import ca.vinaitsolution.pci.analytique.application.vue.TableauExportVue;
import ca.vinaitsolution.pci.analytique.domaine.valeur.FormatFichier;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.WorkbookUtil;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.util.List;

/** Classeur Excel (règle 3, EF-009) : une feuille nommée du titre, en-têtes puis lignes ; toutes les cellules en texte (aucune formule). */
@Component
public class XlsxExportAdaptateur implements FormatExport {

    private final TraductionExportAdaptateur traduction;

    public XlsxExportAdaptateur(TraductionExportAdaptateur traduction) {
        this.traduction = traduction;
    }

    @Override
    public FormatFichier format() {
        return FormatFichier.XLSX;
    }

    @Override
    public byte[] produire(TableauExportVue tableau) {
        return EcritureOfficeAdaptateur.octets(sortie -> {
            try (XSSFWorkbook classeur = new XSSFWorkbook()) {
                Sheet feuille = classeur.createSheet(WorkbookUtil.createSafeSheetName(traduction.titre(tableau)));
                ecrire(feuille.createRow(0), traduction.entetes(tableau));
                for (int rang = 0; rang < tableau.lignes().size(); rang++) {
                    ecrire(feuille.createRow(rang + 1), tableau.lignes().get(rang));
                }
                classeur.write(sortie);
            }
        });
    }

    private static void ecrire(Row ligne, List<String> cellules) {
        for (int colonne = 0; colonne < cellules.size(); colonne++) {
            ligne.createCell(colonne).setCellValue(cellules.get(colonne));
        }
    }
}
