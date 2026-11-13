package ca.vinaitsolution.pci.transmission.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

public record TransmissionId(UUID valeur) {

    public TransmissionId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
