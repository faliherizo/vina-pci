package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

public record DefinitionId(UUID valeur) {

    public DefinitionId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
