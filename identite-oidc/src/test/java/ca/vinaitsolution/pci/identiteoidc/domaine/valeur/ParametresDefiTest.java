package ca.vinaitsolution.pci.identiteoidc.domaine.valeur;

import ca.vinaitsolution.pci.identiteoidc.domaine.exception.ParametresDefiInvalidesException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class ParametresDefiTest {

    @Test
    void doitProposerUneDifficulteDeCentMilleEtDixMinutesParDefaut() {
        // Arrange
        // Act
        ParametresDefi parametres = ParametresDefi.parDefaut();

        // Assert
        assertThat(parametres.borne()).isEqualTo(100_000);
        assertThat(parametres.validite()).isEqualTo(Duration.ofMinutes(10));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    void doitPrendreLesValeursParDefautPourDesReglagesNonSaisis(String nonSaisi) {
        // Arrange
        // Act
        ParametresDefi parametres = ParametresDefi.lire(nonSaisi, nonSaisi);

        // Assert
        assertThat(parametres).isEqualTo(ParametresDefi.parDefaut());
    }

    @Test
    void doitLireLesReglagesSaisis() {
        // Arrange
        // Act
        ParametresDefi parametres = ParametresDefi.lire(" 250000 ", "120");

        // Assert
        assertThat(parametres).isEqualTo(new ParametresDefi(250_000, Duration.ofSeconds(120)));
    }

    @Test
    void doitAdmettreLesLimitesComprises() {
        // Arrange
        // Act
        ParametresDefi minimum = ParametresDefi.lire("1000", "30");
        ParametresDefi maximum = ParametresDefi.lire("10000000", "3600");

        // Assert
        assertThat(minimum.borne()).isEqualTo(ParametresDefi.BORNE_MINIMALE);
        assertThat(maximum.validite()).isEqualTo(Duration.ofSeconds(ParametresDefi.VALIDITE_MAXIMALE_SECONDES));
    }

    @ParameterizedTest
    @CsvSource({
        "beaucoup, 600, defi.borne.illisible",
        "100000, dix, defi.validite.illisible",
        "999, 600, defi.borne.hors-limites",
        "10000001, 600, defi.borne.hors-limites",
        "100000, 29, defi.validite.hors-limites",
        "100000, 3601, defi.validite.hors-limites"
    })
    void doitRefuserUnReglageIllisibleOuHorsLimites(String borne, String validite, String code) {
        // Arrange
        // Act & Assert
        assertThatExceptionOfType(ParametresDefiInvalidesException.class)
            .isThrownBy(() -> ParametresDefi.lire(borne, validite))
            .satisfies(erreur -> assertThat(erreur.code()).isEqualTo(code));
    }

    @Test
    void doitExigerUneDureeDeValidite() {
        // Arrange
        // Act & Assert
        assertThatExceptionOfType(ParametresDefiInvalidesException.class)
            .isThrownBy(() -> new ParametresDefi(100_000, null))
            .satisfies(erreur -> assertThat(erreur.code()).isEqualTo("defi.validite.absente"));
    }
}
