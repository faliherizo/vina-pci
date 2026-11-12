package ca.vinaitsolution.pci.exposition.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

public record InstallationRef(UUID valeur) {

    public InstallationRef {
        Objects.requireNonNull(valeur, "valeur");
    }
}
