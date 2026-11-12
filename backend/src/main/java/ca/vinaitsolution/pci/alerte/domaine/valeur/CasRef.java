package ca.vinaitsolution.pci.alerte.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

public record CasRef(UUID valeur) {

    public CasRef {
        Objects.requireNonNull(valeur, "valeur");
    }
}
