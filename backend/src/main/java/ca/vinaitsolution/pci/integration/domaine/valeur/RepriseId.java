package ca.vinaitsolution.pci.integration.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

/** Identifiant d'une reprise du système maison (ST-47). */
public record RepriseId(UUID valeur) {

    public RepriseId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
