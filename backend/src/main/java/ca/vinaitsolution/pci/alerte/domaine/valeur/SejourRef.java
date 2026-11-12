package ca.vinaitsolution.pci.alerte.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

public record SejourRef(UUID valeur) {

    public SejourRef {
        Objects.requireNonNull(valeur, "valeur");
    }
}
