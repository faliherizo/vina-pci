package ca.vinaitsolution.pci.mortalite.application.vue;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/** Décès actif d'un patient (ST-22) et sa provenance (ST-34) ; la cause est un renseignement de santé, jamais journalisé. */
public record DecesVue(UUID id, UUID patientId, Constat constat, Declaration declaration, Origine origine) {

    /** Installation, date, cause (absente : à compléter) et imputabilité (nom de l'énuméré). */
    public record Constat(UUID installationId, LocalDate date, Optional<String> cause, String imputabilite) {
        @Override
        public String toString() {
            return "Constat[***]";
        }
    }

    /** Auteur et moment d'une déclaration ou d'une modification ; l'auteur d'une réception est {@code hl7:<système source>}. */
    public record Declaration(String auteur, Instant le) {
    }

    /** Provenance de la date et de la cause (noms de l'énuméré), date saisie remplacée par l'ADT, dernière modification (ADR 0044). */
    public record Origine(String date, Optional<String> cause, Optional<LocalDate> dateSaisieRemplacee, Optional<Declaration> modification) {
    }
}
