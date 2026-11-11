package ca.vinaitsolution.pci.precaution.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

/** Identifiant d'une précaution dans le tenant. */
public record PrecautionId(UUID valeur) {

    public PrecautionId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
