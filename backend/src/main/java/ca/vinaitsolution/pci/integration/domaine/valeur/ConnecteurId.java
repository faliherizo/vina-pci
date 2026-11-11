package ca.vinaitsolution.pci.integration.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

public record ConnecteurId(UUID valeur) {

    public ConnecteurId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
