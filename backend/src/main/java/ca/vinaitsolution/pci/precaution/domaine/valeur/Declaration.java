package ca.vinaitsolution.pci.precaution.domaine.valeur;

import java.time.LocalDateTime;
import java.util.Objects;

/** Ce qui est déclaré : patient, installation, type et motif (valeurs des catalogues désignés), début. */
public record Declaration(PatientRef patient, InstallationRef installation, Motivation motivation, LocalDateTime debut) {

    /** Type de précaution et motif, tous deux valeurs du tenant. */
    public record Motivation(ValeurRef type, ValeurRef motif) {

        public Motivation {
            Objects.requireNonNull(type, "type");
            Objects.requireNonNull(motif, "motif");
        }
    }

    public Declaration {
        Objects.requireNonNull(patient, "patient");
        Objects.requireNonNull(installation, "installation");
        Objects.requireNonNull(motivation, "motivation");
        Objects.requireNonNull(debut, "debut");
    }
}
