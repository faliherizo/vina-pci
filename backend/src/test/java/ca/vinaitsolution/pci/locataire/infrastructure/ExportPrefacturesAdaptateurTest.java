package ca.vinaitsolution.pci.locataire.infrastructure;

import ca.vinaitsolution.pci.locataire.application.vue.PrefactureVue;
import ca.vinaitsolution.pci.locataire.infrastructure.export.adaptateur.LignesPrefacturesAdaptateur;
import ca.vinaitsolution.pci.locataire.infrastructure.export.adaptateur.PrefacturesCsvAdaptateur;
import ca.vinaitsolution.pci.locataire.infrastructure.export.adaptateur.PrefacturesXlsxAdaptateur;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.StaticMessageSource;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Écriture des exports de préfactures : une erreur d'entrée-sortie n'est jamais avalée. */
class ExportPrefacturesAdaptateurTest {

    @Test
    void doitPropagerUneErreurDEcritureDuClasseur() {
        // Act & Assert
        assertThatExceptionOfType(UncheckedIOException.class).isThrownBy(() -> PrefacturesXlsxAdaptateur.octets(sortie -> {
            throw new IOException("disque plein");
        }));
    }

    @Test
    void doitEcrireLEnteteEtChaqueLigneEnCellulesTexte() throws IOException {
        // Arrange
        PrefacturesXlsxAdaptateur export = new PrefacturesXlsxAdaptateur(new TableFixe());

        // Act
        byte[] octets = export.produire(List.of());

        // Assert
        Sheet feuille = new XSSFWorkbook(new ByteArrayInputStream(octets)).getSheet("prefactures");
        assertThat(feuille.getLastRowNum()).isEqualTo(2);
        assertThat(feuille.getRow(0).getLastCellNum()).isEqualTo((short) 2);
        assertThat(feuille.getRow(0).getCell(1).getStringCellValue()).isEqualTo("Nom");
        assertThat(feuille.getRow(2).getCell(0).getStringCellValue()).isEqualTo("=B2");
        assertThat(feuille.getRow(2).getCell(1).getStringCellValue()).isEqualTo("Aylmer");
    }

    @Test
    void doitNeutraliserUneFormuleDansUneCelluleCsv() {
        // Act
        String cellule = PrefacturesCsvAdaptateur.cellule("=SOMME(A1)");

        // Assert
        assertThat(cellule).isEqualTo("\"'=SOMME(A1)\"");
    }

    @Test
    void doitNeutraliserUneTabulationOuUnRetourEnTete() {
        // Act
        String tabulation = PrefacturesCsvAdaptateur.cellule("\t=1+1");

        // Assert
        assertThat(tabulation).isEqualTo("\"'\t=1+1\"");
        assertThat(PrefacturesCsvAdaptateur.cellule("\r=1+1")).isEqualTo("\"'\r=1+1\"");
    }

    /** Table de préfactures fixée : deux colonnes, deux lignes dont une cellule ressemblant à une formule. */
    private static final class TableFixe extends LignesPrefacturesAdaptateur {

        TableFixe() {
            super(new StaticMessageSource());
        }

        @Override
        public List<String> entetes() {
            return List.of("Code", "Nom");
        }

        @Override
        public List<List<String>> lignes(List<PrefactureVue> prefactures) {
            return List.of(List.of("HULL", "Hull"), List.of("=B2", "Aylmer"));
        }
    }
}
