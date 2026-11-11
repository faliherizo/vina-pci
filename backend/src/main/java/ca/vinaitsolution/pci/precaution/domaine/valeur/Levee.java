package ca.vinaitsolution.pci.precaution.domaine.valeur;

import java.time.LocalDateTime;
import java.util.Objects;

/** Fin de la précaution et motif de levée (valeur du catalogue désigné). */
public record Levee(LocalDateTime fin, ValeurRef motif) {

    public Levee {
        Objects.requireNonNull(fin, "fin");
        Objects.requireNonNull(motif, "motif");
    }
}
