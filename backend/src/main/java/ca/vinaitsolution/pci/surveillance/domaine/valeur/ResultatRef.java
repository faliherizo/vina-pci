package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

public record ResultatRef(UUID valeur) {

    public ResultatRef {
        Objects.requireNonNull(valeur, "valeur");
    }
}
