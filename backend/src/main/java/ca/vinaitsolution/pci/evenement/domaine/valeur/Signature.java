package ca.vinaitsolution.pci.evenement.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;

import java.time.Instant;
import java.util.Objects;

/** Qui a saisi un événement, et quand (EF-018). */
public record Signature(Acteur acteur, Instant le) {

    public Signature {
        Objects.requireNonNull(acteur, "acteur");
        Objects.requireNonNull(le, "le");
    }
}
