package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

public record CatalogueRef(UUID valeur) {

    public CatalogueRef {
        Objects.requireNonNull(valeur, "valeur");
    }
}
