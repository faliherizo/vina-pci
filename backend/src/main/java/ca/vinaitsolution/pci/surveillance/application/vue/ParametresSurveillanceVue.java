package ca.vinaitsolution.pci.surveillance.application.vue;

import ca.vinaitsolution.pci.referentiel.application.vue.CatalogueVue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Catalogue des programmes désigné, workflow des cas, catalogues à désigner et valeurs proposées aux définitions, aux critères
 * et aux décisions.
 */
public record ParametresSurveillanceVue(Optional<UUID> catalogueProgrammesId, WorkflowVue workflow, List<CatalogueVue> catalogues,
                                        Valeurs valeurs) {

    public ParametresSurveillanceVue {
        catalogues = List.copyOf(catalogues);
    }

    /**
     * Programmes (désignés ici), organismes et spécimens (désignés par le laboratoire), états et motifs (workflow), types
     * d'exposition (désignés dans le module exposition, ST-03 bis).
     */
    public record Valeurs(List<ValeurCatalogueVue> programmes, Laboratoire laboratoire, Workflow workflow,
                          List<ValeurCatalogueVue> expositions) {

        public Valeurs {
            programmes = List.copyOf(programmes);
            expositions = List.copyOf(expositions);
        }

        /** Valeurs sans type d'exposition désigné. */
        public Valeurs(List<ValeurCatalogueVue> programmes, Laboratoire laboratoire, Workflow workflow) {
            this(programmes, laboratoire, workflow, List.of());
        }
    }

    public record Laboratoire(List<ValeurCatalogueVue> organismes, List<ValeurCatalogueVue> specimens) {

        public Laboratoire {
            organismes = List.copyOf(organismes);
            specimens = List.copyOf(specimens);
        }
    }

    public record Workflow(List<ValeurCatalogueVue> etats, List<ValeurCatalogueVue> motifs) {

        public Workflow {
            etats = List.copyOf(etats);
            motifs = List.copyOf(motifs);
        }
    }

    /** Catalogues désignés, état initial et transitions (vides : non configurés). */
    public record WorkflowVue(Optional<UUID> catalogueEtatsId, Optional<UUID> catalogueMotifsId, Optional<UUID> etatInitialId,
                              List<DecisionCasVue.Transition> transitions) {

        public WorkflowVue {
            transitions = List.copyOf(transitions);
        }
    }
}
