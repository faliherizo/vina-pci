package ca.vinaitsolution.pci.eclosion.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

public record EclosionId(UUID valeur) {

    public EclosionId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
