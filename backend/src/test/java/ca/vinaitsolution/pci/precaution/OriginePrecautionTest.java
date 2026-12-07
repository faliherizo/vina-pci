package ca.vinaitsolution.pci.precaution;

import ca.vinaitsolution.pci.precaution.api.dto.OriginePrecautionReponse;
import ca.vinaitsolution.pci.precaution.application.vue.PrecautionReprisVue;
import ca.vinaitsolution.pci.precaution.application.vue.PrecautionVue;
import ca.vinaitsolution.pci.precaution.domaine.valeur.OriginePrecaution;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/** Origine d'une donnée reprise du système maison (ST-54) : conservée dès qu'une donnée est connue, jamais montrée par un toString(). */
class OriginePrecautionTest {

    private static final String NOTES = "Note confidentielle";
    private static final LocalDate LE = LocalDate.parse("2025-03-10");
    private static final String RESULTAT = "POSITIF";

    /** ST-54, conception : seule une origine sans aucune donnée est vide ; une seule donnée suffit à la conserver. */
    @ParameterizedTest
    @MethodSource("origines")
    void doitDireSiLOrigineEstVide(OriginePrecaution origine, boolean estVideAttendu) {
        // Act
        boolean estVide = origine.estVide();

        // Assert
        assertThat(estVide).isEqualTo(estVideAttendu);
    }

    static Stream<Arguments> origines() {
        return Stream.of(
                Arguments.of(new OriginePrecaution(Optional.empty(), Optional.empty(), Optional.empty()), true),
                Arguments.of(new OriginePrecaution(Optional.of(NOTES), Optional.empty(), Optional.empty()), false),
                Arguments.of(new OriginePrecaution(Optional.empty(), Optional.of(LE), Optional.empty()), false),
                Arguments.of(new OriginePrecaution(Optional.empty(), Optional.empty(), Optional.of(RESULTAT)), false));
    }

    /** ST-54, CA-6 : ni note, ni date, ni résultat dans la représentation textuelle d'une origine, à toutes les couches. */
    @ParameterizedTest
    @MethodSource("porteurs")
    void doitMasquerLOrigine(Object porteur, String attendu) {
        // Act
        String texte = porteur.toString();

        // Assert
        assertThat(texte).isEqualTo(attendu).doesNotContain(NOTES, RESULTAT, "2025");
    }

    static Stream<Arguments> porteurs() {
        return Stream.of(
                Arguments.of(new OriginePrecaution(Optional.of(NOTES), Optional.of(LE), Optional.of(RESULTAT)), "OriginePrecaution[***]"),
                Arguments.of(new PrecautionVue.Origine(Optional.of(NOTES), Optional.of(LE), Optional.of(RESULTAT)), "Origine[***]"),
                Arguments.of(new PrecautionReprisVue.Origine(Optional.of(NOTES), Optional.of(LE), Optional.of(RESULTAT)), "Origine[***]"),
                Arguments.of(new OriginePrecautionReponse(NOTES, LE, RESULTAT), "OriginePrecautionReponse[***]"));
    }
}
