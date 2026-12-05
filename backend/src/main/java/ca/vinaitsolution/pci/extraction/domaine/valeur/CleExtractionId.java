package ca.vinaitsolution.pci.extraction.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

public record CleExtractionId(UUID valeur) {

    public CleExtractionId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
