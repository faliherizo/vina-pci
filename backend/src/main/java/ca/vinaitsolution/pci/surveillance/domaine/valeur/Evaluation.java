package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/** Trace d'une évaluation (règle 3) : définition, version appliquée, résultat, issue et critères satisfaits. */
public record Evaluation(EvaluationId id, Application application, boolean estSatisfaite, List<TypeCritere> criteresSatisfaits,
                         Instant evalueLe) {

    /** Version d'une définition appliquée à un résultat. */
    public record Application(DefinitionId definition, int numeroVersion, ResultatRef resultat) {

        public Application {
            Objects.requireNonNull(definition, "definition");
            Objects.requireNonNull(resultat, "resultat");
        }
    }

    public Evaluation {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(application, "application");
        Objects.requireNonNull(evalueLe, "evalueLe");
        criteresSatisfaits = List.copyOf(criteresSatisfaits);
    }
}
