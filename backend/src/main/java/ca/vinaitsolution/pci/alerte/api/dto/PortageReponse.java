package ca.vinaitsolution.pci.alerte.api.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Portage ; {@code fin} nulle : actif. */
public record PortageReponse(UUID id, UUID agentId, LocalDate debut, UUID casId, String declarePar, Instant declareLe,
                             LocalDate fin, UUID motifFinId) {
}
