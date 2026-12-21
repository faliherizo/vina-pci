package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/** Bornes des critères d'exposition et des règles de flux : limites exactes acceptées. */
class BornesValeursSurveillanceTest {

    @Test
    void doitAccepterDesDelaisNuls() {
        // Act
        Critere.Exposition resultat = new Critere.Exposition(Set.of(new ValeurRef(UUID.randomUUID())), 0, 0);

        // Assert
        assertThat(resultat).extracting(Critere.Exposition::heuresMinimum, Critere.Exposition::heuresDepuisRetrait).containsExactly(0, 0);
    }

    @Test
    void doitAccepterDesDelaisMaximaux() {
        // Act
        Critere.Exposition resultat = new Critere.Exposition(Set.of(new ValeurRef(UUID.randomUUID())), Critere.HEURES_MAXIMALES,
                Critere.HEURES_MAXIMALES);

        // Assert
        assertThat(resultat).extracting(Critere.Exposition::heuresMinimum, Critere.Exposition::heuresDepuisRetrait)
                .containsExactly(Critere.HEURES_MAXIMALES, Critere.HEURES_MAXIMALES);
    }

    @Test
    void doitAccepterLeMaximumDeTransitions() {
        // Arrange
        Set<Transition> transitions = Stream.generate(() -> new Transition(new ValeurRef(UUID.randomUUID()), new ValeurRef(UUID.randomUUID())))
                .limit(ReglesWorkflow.MAXIMUM).collect(Collectors.toSet());

        // Act
        ReglesWorkflow resultat = new ReglesWorkflow(new ValeurRef(UUID.randomUUID()), transitions);

        // Assert
        assertThat(resultat).extracting(regles -> regles.transitions().size()).isEqualTo(ReglesWorkflow.MAXIMUM);
    }
}
