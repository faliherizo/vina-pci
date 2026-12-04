package ca.vinaitsolution.pci.analytique.domaine;

import ca.vinaitsolution.pci.analytique.domaine.valeur.TrancheAge;
import ca.vinaitsolution.pci.analytique.domaine.valeur.TranchesAge;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Tranches d'âge définies par le tenant (ST-36 b) : bornes validées, tranche de chaque âge, clé triable et code lisible. */
class TranchesAgeTest {

    private static final TranchesAge PEDIATRIQUES = new TranchesAge(List.of(0, 1, 18, 65));

    @Test
    void doitFormerUneTrancheParBorneLaDerniereOuverte() {
        // Act
        List<TrancheAge> tranches = PEDIATRIQUES.tranches();

        // Assert
        assertThat(tranches).containsExactly(new TrancheAge(0, Optional.of(0)), new TrancheAge(1, Optional.of(17)),
                new TrancheAge(18, Optional.of(64)), new TrancheAge(65, Optional.empty()));
        assertThat(tranches).extracting(TrancheAge::code).containsExactly("0-0", "1-17", "18-64", "65+");
        assertThat(tranches).extracting(TrancheAge::cle).containsExactly("000", "001", "018", "065");
    }

    @Test
    void doitRangerChaqueAgeDansSaTranche() {
        // Act
        Optional<TrancheAge> adulte = PEDIATRIQUES.tranche(64);

        // Assert
        assertThat(adulte).contains(new TrancheAge(18, Optional.of(64)));
        assertThat(PEDIATRIQUES.tranche(0)).contains(new TrancheAge(0, Optional.of(0)));
        assertThat(PEDIATRIQUES.tranche(17)).contains(new TrancheAge(1, Optional.of(17)));
        assertThat(PEDIATRIQUES.tranche(150)).contains(new TrancheAge(65, Optional.empty()));
    }

    @Test
    void doitLaisserSansTrancheUnAgeSousLaPremiereBorne() {
        // Arrange
        TranchesAge adultes = new TranchesAge(List.of(18, 65));

        // Act
        Optional<TrancheAge> enfant = adultes.tranche(12);

        // Assert
        assertThat(enfant).isEmpty();
    }

    static Stream<List<Integer>> bornesInvalides() {
        return Stream.of(List.of(), List.of(-1, 18), List.of(0, 151), List.of(18, 18), List.of(65, 18),
                IntStream.rangeClosed(0, 12).boxed().toList());
    }

    @ParameterizedTest
    @MethodSource("bornesInvalides")
    void doitRefuserDesBornesInvalides(List<Integer> bornes) {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new TranchesAge(bornes))
                .satisfies(erreur -> assertThat(erreur.erreurs()).containsExactly(
                        new ErreurChamp("bornes", "analytique.tranches-age.bornes-invalides")));
    }

    @Test
    void doitAccepterDouzeBornesDeZeroACentCinquante() {
        // Act
        TranchesAge douze = new TranchesAge(List.of(0, 1, 2, 5, 10, 15, 18, 30, 45, 65, 85, 150));

        // Assert
        assertThat(douze.tranches()).hasSize(TranchesAge.BORNES_MAXIMALES).last().isEqualTo(new TrancheAge(150, Optional.empty()));
    }
}
