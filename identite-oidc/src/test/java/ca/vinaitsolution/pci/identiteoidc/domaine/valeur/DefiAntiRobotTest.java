package ca.vinaitsolution.pci.identiteoidc.domaine.valeur;

import ca.vinaitsolution.pci.identiteoidc.domaine.exception.DefiAntiRobotInvalideException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class DefiAntiRobotTest {

    private static final Instant ECHEANCE = Instant.parse("2026-12-07T15:10:00Z");

    @Test
    void doitEtreEchuSeulementApresSonEcheance() {
        // Arrange
        DefiAntiRobot defi = new DefiAntiRobot("ab", "cd", 1, ECHEANCE);

        // Act
        boolean avant = defi.estEchuA(ECHEANCE.minusMillis(1));
        boolean aLEcheance = defi.estEchuA(ECHEANCE);
        boolean apres = defi.estEchuA(ECHEANCE.plusMillis(1));

        // Assert
        assertThat(avant).isFalse();
        assertThat(aLEcheance).isFalse();
        assertThat(apres).isTrue();
    }

    @ParameterizedTest
    @CsvSource({"'', cd, 1", "' ', cd, 1", "ab, '', 1", "ab, ' ', 1", "ab, cd, 0"})
    void doitRefuserUnDefiIncomplet(String sel, String empreinte, int borne) {
        // Arrange
        // Act & Assert
        assertThatExceptionOfType(DefiAntiRobotInvalideException.class)
            .isThrownBy(() -> new DefiAntiRobot(sel, empreinte, borne, ECHEANCE))
            .satisfies(erreur -> assertThat(erreur.code()).startsWith("defi."));
    }

    @Test
    void doitExigerSelEmpreinteEtEcheance() {
        // Arrange
        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> new DefiAntiRobot(null, "cd", 1, ECHEANCE));
        assertThatNullPointerException().isThrownBy(() -> new DefiAntiRobot("ab", null, 1, ECHEANCE));
        assertThatNullPointerException().isThrownBy(() -> new DefiAntiRobot("ab", "cd", 1, null));
    }
}
