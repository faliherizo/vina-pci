package ca.vinaitsolution.pci.analytique.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

public record IndicateurId(UUID valeur) {

    public IndicateurId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
