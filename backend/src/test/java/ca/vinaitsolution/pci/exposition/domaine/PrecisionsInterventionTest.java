package ca.vinaitsolution.pci.exposition.domaine;

import ca.vinaitsolution.pci.exposition.domaine.valeur.PrecisionsIntervention;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/** ST-21 : précisions bornées ; un code vide n'est pas une précision. ST-37 : le chirurgien n'est qu'un code du référentiel. */
class PrecisionsInterventionTest {

    @ParameterizedTest
    @CsvSource({"' '", "C1234567890123456789012345678901234567890"})
    void doitRefuserUnCodeDeChirurgienVideOuPlusLongQuUnCodeDuReferentiel(String code) {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new PrecisionsIntervention.Chirurgien(code));
    }

    @Test
    void doitAccepterUnCodeDeChirurgienDeQuaranteCaracteres() {
        // Arrange
        String code = "C".repeat(PrecisionsIntervention.CODE_CHIRURGIEN_MAXIMAL);

        // Act
        PrecisionsIntervention.Chirurgien chirurgien = new PrecisionsIntervention.Chirurgien(code);

        // Assert
        assertThat(chirurgien.code()).hasSize(40);
    }

    @ParameterizedTest
    @CsvSource({"' '", "T123456789012345678901"})
    void doitRefuserUnTypeDeChirurgieVideOuTropLong(String type) {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new PrecisionsIntervention(Optional.empty(), Optional.of(type)));
    }
}
