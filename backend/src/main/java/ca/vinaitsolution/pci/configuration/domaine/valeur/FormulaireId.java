package ca.vinaitsolution.pci.configuration.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

public record FormulaireId(UUID valeur) {

    public FormulaireId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
