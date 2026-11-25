package ca.vinaitsolution.pci.mortalite.domaine.valeur;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/** Cas de surveillance du patient (programme, début, acquisition nosocomiale ou non : ST-17), tel que lu du module surveillance. */
public record Diagnostic(UUID cas, UUID programme, LocalDate debut, boolean estNosocomial) {

    public Diagnostic {
        Objects.requireNonNull(cas, "cas");
        Objects.requireNonNull(programme, "programme");
        Objects.requireNonNull(debut, "debut");
    }
}
