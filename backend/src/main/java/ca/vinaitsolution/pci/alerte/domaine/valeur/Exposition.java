package ca.vinaitsolution.pci.alerte.domaine.valeur;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/** Exposition d'un patient au patient index (ST-17) : installation et unité partagées, intervalle commun. */
public record Exposition(PatientRef patient, UUID installation, UUID unite, LocalDateTime debut, LocalDateTime fin) {

    public Exposition {
        Objects.requireNonNull(patient, "patient");
        Objects.requireNonNull(installation, "installation");
        Objects.requireNonNull(unite, "unite");
        Objects.requireNonNull(debut, "debut");
        Objects.requireNonNull(fin, "fin");
        if (fin.isBefore(debut)) {
            throw new IllegalArgumentException("Exposition terminée avant son début");
        }
    }

    public long minutes() {
        return Duration.between(debut, fin).toMinutes();
    }
}
