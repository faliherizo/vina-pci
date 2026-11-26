package ca.vinaitsolution.pci.identite.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

public record IdentiteExterneId(UUID valeur) {

    public IdentiteExterneId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
