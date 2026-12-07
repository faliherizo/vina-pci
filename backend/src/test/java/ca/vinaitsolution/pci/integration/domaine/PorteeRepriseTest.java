package ca.vinaitsolution.pci.integration.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.integration.domaine.valeur.PorteeReprise;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Portée d'une reprise choisie par le pilote (ST-52, réponse D-99). */
class PorteeRepriseTest {

    private static final LocalDate AUJOURDHUI = LocalDate.parse("2026-12-07");

    /** CA-1 : sans date saisie, deux ans avant le jour, tous les agents. */
    @Test
    void doitRetenirDeuxAnsSansDateSaisie() {
        // Act
        PorteeReprise portee = PorteeReprise.de(Optional.empty(), List.of(), AUJOURDHUI);

        // Assert
        assertThat(portee.depuis()).isEqualTo(LocalDate.parse("2024-12-07"));
        assertThat(portee.retient("CDIFF")).isTrue();
    }

    /** CA-2 : une date antérieure à la portée est avant ; le jour même ne l'est pas. */
    @Test
    void doitJugerUneDateAuRegardDeLaDateSaisie() {
        // Arrange
        PorteeReprise portee = PorteeReprise.de(Optional.of(LocalDate.parse("2011-01-01")), List.of(), AUJOURDHUI);

        // Act
        List<Boolean> avant = Stream.of("2010-12-31", "2011-01-01", "2020-05-05").map(jour -> portee.estAvant(LocalDate.parse(jour))).toList();

        // Assert
        assertThat(avant).containsExactly(true, false, false);
    }

    /** CA-2 : le jour même est admis comme date « depuis ». */
    @Test
    void doitAdmettreLeJourMeme() {
        // Act
        PorteeReprise portee = PorteeReprise.de(Optional.of(AUJOURDHUI), List.of(), AUJOURDHUI);

        // Assert
        assertThat(portee.depuis()).isEqualTo(AUJOURDHUI);
    }

    /** CA-3 : une date future est refusée sur le champ {@code depuis}. */
    @Test
    void doitRefuserUneDateFuture() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> PorteeReprise.de(Optional.of(AUJOURDHUI.plusDays(1)), List.of(), AUJOURDHUI))
                .satisfies(refus -> assertThat(refus.erreurs()).containsExactly(
                        new ErreurChamp("depuis", "integration.reprise.depuis-future")));
    }

    /** CA-4 : seuls les agents listés sont retenus, sans égard à la casse ni aux blancs ; codes triés au rapport. */
    @Test
    void doitRetenirLesSeulsAgentsListes() {
        // Arrange
        PorteeReprise portee = PorteeReprise.de(Optional.empty(), List.of(" sarm ", "ERV", "Erv"), AUJOURDHUI);

        // Act
        List<Boolean> retenus = Stream.of("SARM", " erv", "CDIFF").map(portee::retient).toList();

        // Assert
        assertThat(retenus).containsExactly(true, true, false);
        assertThat(portee.agentsTries()).containsExactly("ERV", "SARM");
    }

    /** CA-5 : plus de 50 codes, un code vide, trop long ou portant un saut de ligne est refusé sur le champ {@code agents}. */
    @Test
    void doitRefuserUneListeDAgentsInvalide() {
        // Arrange
        List<List<String>> invalides = List.of(Collections.nCopies(51, "SARM"), List.of(" "), List.of("A".repeat(101)),
                List.of("SARM\nERV"), Collections.singletonList(null));

        // Act
        List<List<ErreurChamp>> refus = invalides.stream().map(PorteeRepriseTest::refus).toList();

        // Assert
        assertThat(refus).allSatisfy(erreurs -> assertThat(erreurs).containsExactly(
                new ErreurChamp("agents", "integration.reprise.agents-invalides")));
    }

    /** CA-5 : 50 codes de 100 caractères sont admis. */
    @Test
    void doitAdmettreLesBornesDeLaListe() {
        // Arrange
        List<String> codes = Stream.iterate(10, rang -> rang + 1).limit(50).map(rang -> rang + "A".repeat(98)).toList();

        // Act
        PorteeReprise portee = PorteeReprise.de(Optional.empty(), codes, AUJOURDHUI);

        // Assert
        assertThat(portee.agents()).hasSize(50);
    }

    private static List<ErreurChamp> refus(List<String> agents) {
        try {
            PorteeReprise.de(Optional.empty(), agents, AUJOURDHUI);
            return List.of();
        } catch (ValidationEchouee refus) {
            return refus.erreurs();
        }
    }
}
