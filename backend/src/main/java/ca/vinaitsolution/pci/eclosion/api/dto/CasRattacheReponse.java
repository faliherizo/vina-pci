package ca.vinaitsolution.pci.eclosion.api.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Cas rattaché : ce que surveillance en dit (nul s'il n'est plus lisible) et la trace du rattachement. */
public record CasRattacheReponse(UUID casId, UUID patientId, UUID programmeId, UUID installationId, LocalDate debut, String justification,
                                 String rattachePar, Instant rattacheLe) {
}
