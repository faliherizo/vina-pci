package ca.vinaitsolution.pci.mortalite.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

public record DecesId(UUID valeur) {

    public DecesId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
