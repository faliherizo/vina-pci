package ca.vinaitsolution.pci.exposition.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

public record ExpositionId(UUID valeur) {

    public ExpositionId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
