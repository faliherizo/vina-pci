package ca.vinaitsolution.pci.patient.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

/** Identifiant d'une fusion de dossiers dans son tenant. */
public record FusionId(UUID valeur) {

    public FusionId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
