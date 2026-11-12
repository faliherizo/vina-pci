package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

public record CasId(UUID valeur) {

    public CasId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
