package ca.vinaitsolution.pci.precaution.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

/** Valeur d'un catalogue du tenant (type, motif, motif de levée), par son identifiant seulement. */
public record ValeurRef(UUID valeur) {

    public ValeurRef {
        Objects.requireNonNull(valeur, "valeur");
    }
}
