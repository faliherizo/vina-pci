package ca.vinaitsolution.pci.audit.infrastructure.preuves.adaptateur;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/** RFC 4180 : un champ du journal des consultations est cité dès qu'il contient une virgule, un guillemet ou une fin de ligne. */
class ChampCsvPreuvesTest {

    static Stream<Arguments> champs() {
        return Stream.of(Arguments.of("a,b", "\"a,b\""), Arguments.of("a\"b", "\"a\"\"b\""), Arguments.of("a\nb", "\"a\nb\""),
                Arguments.of("a\rb", "\"a\rb\""), Arguments.of("ab", "ab"));
    }

    @ParameterizedTest
    @MethodSource("champs")
    void doitCiterLesSeulsChampsQuiLExigent(String valeur, String attendu) {
        // Act
        String champ = ArchivePreuvesZipAdaptateur.champ(valeur);

        // Assert
        assertThat(champ).isEqualTo(attendu);
    }
}
