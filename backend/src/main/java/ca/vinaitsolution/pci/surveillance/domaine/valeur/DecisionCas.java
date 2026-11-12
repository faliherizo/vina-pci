package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Décision humaine sur un cas (ST-02, règle 3 ; EF-018), en ajout seul : transition appliquée, motif, auteur, horodatage et, pour
 * un cas détecté, la version de définition qui l'a produit.
 */
public record DecisionCas(DecisionId id, CasId cas, Transition transition, Motivation motivation,
                          Optional<Evaluation.Application> application) {

    /** Ce que la personne demande : état d'arrivée et motif. */
    public record Demande(DecisionId id, ValeurRef arrivee, Motivation motivation) {

        public Demande {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(arrivee, "arrivee");
            Objects.requireNonNull(motivation, "motivation");
        }
    }

    /** Motif, auteur et moment de la décision. */
    public record Motivation(ValeurRef motif, Acteur auteur, Instant decideLe) {

        public Motivation {
            Objects.requireNonNull(motif, "motif");
            Objects.requireNonNull(auteur, "auteur");
            Objects.requireNonNull(decideLe, "decideLe");
        }
    }

    public DecisionCas {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(cas, "cas");
        Objects.requireNonNull(transition, "transition");
        Objects.requireNonNull(motivation, "motivation");
        Objects.requireNonNull(application, "application");
    }
}
