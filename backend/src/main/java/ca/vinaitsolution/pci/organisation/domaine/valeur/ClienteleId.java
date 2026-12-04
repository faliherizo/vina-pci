package ca.vinaitsolution.pci.organisation.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

/** Clientèle d'une unité (ST-36 b) : valeur du catalogue que le tenant a désigné (pédiatrie, néonatologie…), jamais une énumération. */
public record ClienteleId(UUID valeur) {

    public ClienteleId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
