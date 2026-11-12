package ca.vinaitsolution.pci.alerte.domaine.valeur;

import java.time.LocalDate;
import java.util.Objects;

/** Fin d'un portage : date, motif du catalogue désigné et signature (règle 6). */
public record LeveePortage(LocalDate fin, ValeurRef motif, Signature signature) {

    public LeveePortage {
        Objects.requireNonNull(fin, "fin");
        Objects.requireNonNull(motif, "motif");
        Objects.requireNonNull(signature, "signature");
    }
}
