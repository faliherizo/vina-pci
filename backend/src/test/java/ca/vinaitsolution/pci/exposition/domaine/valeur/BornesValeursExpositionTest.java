package ca.vinaitsolution.pci.exposition.domaine.valeur;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/** Bornes des précisions d'intervention et des dénombrements : limites exactes acceptées. */
class BornesValeursExpositionTest {

    @Test
    void doitAccepterUnTypeDeChirurgieDeLongueurMaximale() {
        // Act
        PrecisionsIntervention resultat = new PrecisionsIntervention(Optional.empty(),
                Optional.of("c".repeat(PrecisionsIntervention.CODE_MAXIMAL)));

        // Assert
        assertThat(resultat).extracting(precisions -> precisions.typeChirurgie().orElseThrow().length()).isEqualTo(PrecisionsIntervention.CODE_MAXIMAL);
    }

    @Test
    void doitAccepterLeMaximumDeTypesDenombres() {
        // Arrange
        Map<ValeurRef, ModeDenombrement> modes = Stream.generate(() -> new ValeurRef(UUID.randomUUID())).limit(Denombrements.MAXIMUM)
                .collect(Collectors.toMap(Function.identity(), type -> ModeDenombrement.JOURS));

        // Act
        Denombrements resultat = new Denombrements(modes);

        // Assert
        assertThat(resultat).extracting(denombrements -> denombrements.modes().size()).isEqualTo(Denombrements.MAXIMUM);
    }
}
