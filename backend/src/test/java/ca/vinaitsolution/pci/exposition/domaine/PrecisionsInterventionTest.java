package ca.vinaitsolution.pci.exposition.domaine;

import ca.vinaitsolution.pci.exposition.domaine.valeur.PrecisionsIntervention;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/** ST-21 : précisions bornées ; un code vide n'est pas une précision. */
class PrecisionsInterventionTest {

    @ParameterizedTest
    @CsvSource(value = {"' ', Dr", "C123456789012345678901, Dr", "C100, LONG"}, nullValues = "AUCUN")
    void doitRefuserUnChirurgienInvalide(String code, String nom) {
        // Arrange
        String nomEprouve = "LONG".equals(nom) ? "N".repeat(251) : nom;

        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new PrecisionsIntervention.Chirurgien(code, nomEprouve));
    }

    @ParameterizedTest
    @CsvSource({"' '", "T123456789012345678901"})
    void doitRefuserUnTypeDeChirurgieVideOuTropLong(String type) {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new PrecisionsIntervention(Optional.empty(), Optional.of(type)));
    }
}
