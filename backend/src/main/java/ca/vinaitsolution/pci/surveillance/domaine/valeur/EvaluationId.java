package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

public record EvaluationId(UUID valeur) {

    public EvaluationId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
