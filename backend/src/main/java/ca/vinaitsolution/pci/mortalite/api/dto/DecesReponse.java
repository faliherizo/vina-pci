package ca.vinaitsolution.pci.mortalite.api.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Décès actif d'un patient ; {@code cause} nulle : à compléter (décès reçu de l'ADT sans cause, ST-34). */
public record DecesReponse(UUID id, UUID patientId, UUID installationId, LocalDate date, String cause, String imputabilite,
                           String declarePar, Instant declareLe, OrigineReponse origine) {

    @Override
    public String toString() {
        return "DecesReponse[***]";
    }

    /**
     * Provenance (ST-34, ADR 0044) : {@code date} et {@code cause} valent {@code SAISIE} ou {@code INTERFACE} ({@code cause} nulle sans
     * cause) ; date saisie que l'ADT a remplacée ; dernière modification (auteur {@code hl7:<système>} pour une réception).
     */
    public record OrigineReponse(String date, String cause, LocalDate dateSaisieRemplacee, String modifiePar, Instant modifieLe) {
    }
}
