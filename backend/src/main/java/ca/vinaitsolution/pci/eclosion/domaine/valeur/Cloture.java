package ca.vinaitsolution.pci.eclosion.domaine.valeur;

import java.time.LocalDate;
import java.util.Objects;

/** Fin d'une éclosion : date et signature (règle 3). */
public record Cloture(LocalDate fin, Signature signature) {

    public Cloture {
        Objects.requireNonNull(fin, "fin");
        Objects.requireNonNull(signature, "signature");
    }
}
