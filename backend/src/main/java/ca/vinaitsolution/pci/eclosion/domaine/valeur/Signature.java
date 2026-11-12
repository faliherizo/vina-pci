package ca.vinaitsolution.pci.eclosion.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;

import java.time.Instant;
import java.util.Objects;

/** Qui a agi et quand (ouverture, rattachement, clôture : EF-018). */
public record Signature(Acteur auteur, Instant le) {

    public Signature {
        Objects.requireNonNull(auteur, "auteur");
        Objects.requireNonNull(le, "le");
    }
}
