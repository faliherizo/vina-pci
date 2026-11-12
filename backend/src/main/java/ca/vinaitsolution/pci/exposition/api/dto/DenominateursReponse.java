package ca.vinaitsolution.pci.exposition.api.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Dénominateurs d'une installation sur une période (CA-3). */
public record DenominateursReponse(UUID installationId, LocalDate debut, LocalDate fin, long patientsJours, List<DenominateurReponse> valeurs) {
}
