package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

public record PatientRef(UUID valeur) {

    public PatientRef {
        Objects.requireNonNull(valeur, "valeur");
    }
}
