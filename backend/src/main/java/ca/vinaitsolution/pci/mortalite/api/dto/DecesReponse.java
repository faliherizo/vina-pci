package ca.vinaitsolution.pci.mortalite.api.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Décès actif d'un patient. */
public record DecesReponse(UUID id, UUID patientId, UUID installationId, LocalDate date, String cause, String imputabilite,
                           String declarePar, Instant declareLe) {

    @Override
    public String toString() {
        return "DecesReponse[***]";
    }
}
