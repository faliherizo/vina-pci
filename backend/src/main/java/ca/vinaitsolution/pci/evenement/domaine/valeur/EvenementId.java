package ca.vinaitsolution.pci.evenement.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

public record EvenementId(UUID valeur) {

    public EvenementId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
