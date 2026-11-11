package ca.vinaitsolution.pci.precaution.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

/** Patient visé (module patient, par son identifiant seulement). */
public record PatientRef(UUID valeur) {

    public PatientRef {
        Objects.requireNonNull(valeur, "valeur");
    }
}
