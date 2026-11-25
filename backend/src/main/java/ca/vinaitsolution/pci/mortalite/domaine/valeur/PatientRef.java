package ca.vinaitsolution.pci.mortalite.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

/** Référence logique au patient du module patient (aucune donnée d'identité ici). */
public record PatientRef(UUID valeur) {

    public PatientRef {
        Objects.requireNonNull(valeur, "valeur");
    }
}
