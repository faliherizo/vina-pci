package ca.vinaitsolution.pci.integration.domaine;

import ca.vinaitsolution.pci.integration.domaine.valeur.DecesTransmis;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/** Décès transmis par l'ADT (ST-34, R-1, R-10) : un seul champ de décès suffit à le rendre non vide ; la cause est masquée. */
class DecesTransmisTest {

    static Stream<Arguments> unSeulChamp() {
        return Stream.of(
                Arguments.of(new DecesTransmis(Optional.of(LocalDate.parse("2026-11-01")), false, Optional.empty(), Optional.empty())),
                Arguments.of(new DecesTransmis(Optional.empty(), true, Optional.empty(), Optional.empty())),
                Arguments.of(new DecesTransmis(Optional.empty(), false, Optional.of("20"), Optional.empty())));
    }

    @ParameterizedTest
    @MethodSource("unSeulChamp")
    void unSeulChampDeDecesRendLeSignalementNonVide(DecesTransmis deces) {
        // Act
        boolean estVide = deces.estVide();

        // Assert
        assertThat(estVide).isFalse();
    }

    @Test
    void laCauseSeuleNeDesignePasUnDeces() {
        // Arrange
        DecesTransmis deces = new DecesTransmis(Optional.empty(), false, Optional.empty(), Optional.of("Sepsis"));

        // Act
        boolean estVide = deces.estVide();

        // Assert
        assertThat(estVide).isTrue();
    }

    @Test
    void doitMasquerLaCause() {
        // Arrange
        DecesTransmis deces = new DecesTransmis(Optional.empty(), true, Optional.of("20"), Optional.of("Sepsis"));

        // Act
        String texte = deces.toString();

        // Assert
        assertThat(texte).isEqualTo("DecesTransmis[indique=true, disposition=20, cause=***]").doesNotContain("Sepsis");
    }
}
