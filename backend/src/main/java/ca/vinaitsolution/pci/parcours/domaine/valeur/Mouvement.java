package ca.vinaitsolution.pci.parcours.domaine.valeur;

import java.time.LocalDateTime;
import java.util.Objects;

/** Présence du patient dans une unité à partir d'un moment. */
public record Mouvement(UniteRef unite, LocalDateTime debut, NatureMouvement nature) {

    public Mouvement {
        Objects.requireNonNull(unite, "unite");
        Objects.requireNonNull(debut, "debut");
        Objects.requireNonNull(nature, "nature");
    }
}
