package ca.vinaitsolution.pci.integration.domaine;

import ca.vinaitsolution.pci.integration.domaine.valeur.ContexteCliniqueTransmis;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/** Contexte clinique transmis (ST-16 a ; ST-33 : type d'admission) : un seul champ renseigné suffit à le rendre non vide. */
class ContexteCliniqueTransmisTest {

    static Stream<Arguments> contextesPartiels() {
        return Stream.of(
                Arguments.of("médecin", new ContexteCliniqueTransmis(Optional.of(new ContexteCliniqueTransmis.Medecin("M-1", "Tremblay")),
                        Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty())),
                Arguments.of("spécialité", new ContexteCliniqueTransmis(Optional.empty(), Optional.of("MED"), Optional.empty(),
                        Optional.empty(), Optional.empty())),
                Arguments.of("raison", new ContexteCliniqueTransmis(Optional.empty(), Optional.empty(), Optional.of("CHIR"),
                        Optional.empty(), Optional.empty())),
                Arguments.of("type d'admission", new ContexteCliniqueTransmis(Optional.empty(), Optional.empty(), Optional.empty(),
                        Optional.empty(), Optional.of("E"))),
                Arguments.of("diagnostic", new ContexteCliniqueTransmis(Optional.empty(), Optional.empty(), Optional.empty(),
                        Optional.of(new ContexteCliniqueTransmis.Diagnostic("A41.9", "Sepsis", "CIM-10-CA")), Optional.empty())));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("contextesPartiels")
    void unSeulChampRenseigneRendLeContexteNonVide(String champ, ContexteCliniqueTransmis contexte) {
        // Arrange (contexte fourni)

        // Act
        boolean estVide = contexte.estVide();

        // Assert
        assertThat(estVide).isFalse();
    }

    @Test
    void leContexteSansChampEstVide() {
        // Arrange
        ContexteCliniqueTransmis contexte = ContexteCliniqueTransmis.VIDE;

        // Act
        boolean estVide = contexte.estVide();

        // Assert
        assertThat(estVide).isTrue();
    }

    @Test
    void doitMasquerLeDiagnosticEtNeMontrerQueLaSpecialite() {
        // Arrange
        ContexteCliniqueTransmis.Diagnostic sepsis = new ContexteCliniqueTransmis.Diagnostic("A41.9", "Sepsis", "CIM-10-CA");
        ContexteCliniqueTransmis contexte = new ContexteCliniqueTransmis(Optional.empty(), Optional.of("MED"), Optional.empty(),
                Optional.of(sepsis), Optional.empty());

        // Act
        String texte = contexte.toString();

        // Assert
        assertThat(texte).isEqualTo("ContexteCliniqueTransmis[specialite=MED, diagnostic=***]");
        assertThat(sepsis).hasToString("Diagnostic[***]");
    }
}
