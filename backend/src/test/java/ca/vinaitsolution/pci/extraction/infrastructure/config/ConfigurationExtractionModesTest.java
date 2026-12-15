package ca.vinaitsolution.pci.extraction.infrastructure.config;

import ca.vinaitsolution.pci.extraction.domaine.valeur.ModeCompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.ModesComptesOdbc;
import ca.vinaitsolution.pci.extraction.infrastructure.proprietes.ProprietesOdbc;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

/**
 * Modes de compte ODBC offerts selon la configuration (ST-77, CA-3 et CA-4) : MOT_DE_PASSE par défaut ; ENTRA seul sur Azure SQL ;
 * ENTRA déclaré sur PostgreSQL fait échouer le démarrage plutôt qu'un refus à l'usage.
 */
class ConfigurationExtractionModesTest {

    private final ConfigurationExtraction configuration = new ConfigurationExtraction();

    @Test
    void doitOffrirLeMotDePasseQuandRienNEstDeclare() {
        // Act
        ModesComptesOdbc modes = configuration.modesComptesOdbcPostgresql(proprietes(List.of()));

        // Assert
        assertThat(modes.offerts()).containsExactly(ModeCompteOdbc.MOT_DE_PASSE);
    }

    @Test
    void doitRefuserEntraAuDemarrageSurPostgresql() {
        // Arrange
        ProprietesOdbc entra = proprietes(List.of(ModeCompteOdbc.MOT_DE_PASSE, ModeCompteOdbc.ENTRA));

        // Act & Assert
        assertThatIllegalStateException().isThrownBy(() -> configuration.modesComptesOdbcPostgresql(entra))
                .withMessageContaining("ENTRA");
    }

    @Test
    void doitOffrirEntraSeulSurAzureSql() {
        // Act
        ModesComptesOdbc modes = configuration.modesComptesOdbcSqlServer(proprietes(List.of(ModeCompteOdbc.ENTRA)));

        // Assert
        assertThat(modes.offerts()).containsExactly(ModeCompteOdbc.ENTRA);
    }

    private static ProprietesOdbc proprietes(List<ModeCompteOdbc> modes) {
        return new ProprietesOdbc("bd.exemple.local", 1433, "pci", modes);
    }
}
