package ca.vinaitsolution.pci.surveillance.api.mappeur;

import ca.vinaitsolution.pci.surveillance.api.dto.ParametresSurveillanceReponse;
import ca.vinaitsolution.pci.surveillance.api.dto.ReglesWorkflowDemande;
import ca.vinaitsolution.pci.surveillance.application.vue.DecisionCasVue;
import ca.vinaitsolution.pci.surveillance.application.vue.ParametresSurveillanceVue;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class SurveillanceMappeurTest {

    @Test
    void doitRendreChaqueTransitionDuWorkflow() {
        // Arrange
        UUID depart = UUID.randomUUID();
        UUID arrivee = UUID.randomUUID();
        ParametresSurveillanceVue vue = new ParametresSurveillanceVue(Optional.empty(), new ParametresSurveillanceVue.WorkflowVue(
                Optional.empty(), Optional.empty(), Optional.of(depart), List.of(new DecisionCasVue.Transition(depart, arrivee))), List.of(),
                new ParametresSurveillanceVue.Valeurs(List.of(), new ParametresSurveillanceVue.Laboratoire(List.of(), List.of()),
                        new ParametresSurveillanceVue.Workflow(List.of(), List.of()), List.of()));

        // Act
        ParametresSurveillanceReponse reponse = SurveillanceMappeur.parametres(vue);

        // Assert
        assertThat(reponse.workflow().transitions()).containsExactly(new ReglesWorkflowDemande.TransitionDemande(depart, arrivee));
    }
}
