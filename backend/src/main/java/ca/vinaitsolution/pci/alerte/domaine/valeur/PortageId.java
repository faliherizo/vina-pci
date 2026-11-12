package ca.vinaitsolution.pci.alerte.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

public record PortageId(UUID valeur) {

    public PortageId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
