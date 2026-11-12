package ca.vinaitsolution.pci.alerte.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

public record AlerteId(UUID valeur) {

    public AlerteId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
