package ca.vinaitsolution.pci.mortalite.application.vue;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Décès signalé par un message ADT (ST-34), en types neutres : patient et installation du séjour, système source du connecteur, puis
 * ce que le message porte — date du décès (PID-29), indicateur (PID-30 = Y), disposition de sortie (PV1-36, code du système source),
 * cause (PDA-1) et, pour une sortie, sa date. La cause, renseignement de santé, n'apparaît dans aucune trace.
 */
public record DecesSignaleVue(UUID patientId, UUID installationId, String systemeSource, Signalement signalement) {

    public DecesSignaleVue {
        Objects.requireNonNull(patientId, "patientId");
        Objects.requireNonNull(installationId, "installationId");
        Objects.requireNonNull(systemeSource, "systemeSource");
        Objects.requireNonNull(signalement, "signalement");
    }

    /** Champs de décès du message ; chacun peut manquer. */
    public record Signalement(Optional<LocalDate> date, boolean estIndique, Optional<String> disposition, Optional<String> cause,
                              Optional<LocalDate> sortie) {

        public Signalement {
            Objects.requireNonNull(date, "date");
            Objects.requireNonNull(disposition, "disposition");
            Objects.requireNonNull(cause, "cause");
            Objects.requireNonNull(sortie, "sortie");
        }

        @Override
        public String toString() {
            return "Signalement[indique=" + estIndique + ", disposition=" + disposition.orElse("") + ", cause=***]";
        }
    }
}
