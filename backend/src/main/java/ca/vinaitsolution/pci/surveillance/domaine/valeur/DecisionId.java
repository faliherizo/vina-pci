package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

public record DecisionId(UUID valeur) {

    public DecisionId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
