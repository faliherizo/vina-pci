package ca.vinaitsolution.pci.parcours.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

public record RendezVousId(UUID valeur) {

    public RendezVousId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
