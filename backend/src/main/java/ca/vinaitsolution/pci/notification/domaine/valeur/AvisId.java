package ca.vinaitsolution.pci.notification.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

/** Identifiant d'un avis dans l'application (ST-32). */
public record AvisId(UUID valeur) {

    public AvisId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
