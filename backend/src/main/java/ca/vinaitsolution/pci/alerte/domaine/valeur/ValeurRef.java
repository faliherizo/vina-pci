package ca.vinaitsolution.pci.alerte.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

public record ValeurRef(UUID valeur) {

    public ValeurRef {
        Objects.requireNonNull(valeur, "valeur");
    }
}
