package ca.vinaitsolution.pci.mortalite.application.vue;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Décès actif d'un patient (ST-22) ; la cause est un renseignement de santé, jamais journalisé. */
public record DecesVue(UUID id, UUID patientId, Constat constat, Declaration declaration) {

    /** Installation, date, cause et imputabilité (nom de l'énuméré). */
    public record Constat(UUID installationId, LocalDate date, String cause, String imputabilite) {
        @Override
        public String toString() {
            return "Constat[***]";
        }
    }

    /** Auteur et moment de la déclaration. */
    public record Declaration(String auteur, Instant le) {
    }
}
