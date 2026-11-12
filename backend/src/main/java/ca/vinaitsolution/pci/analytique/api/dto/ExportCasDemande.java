package ca.vinaitsolution.pci.analytique.api.dto;

import java.time.LocalDate;
import java.util.UUID;

/** Export de la liste des cas ; nominatif demandé : permission et motif exigés, sinon dé-identifié (CA-2). */
public record ExportCasDemande(UUID programmeId, UUID installationId, LocalDate debut, LocalDate fin, String format, Boolean nominatif,
                               String motif) {
}
