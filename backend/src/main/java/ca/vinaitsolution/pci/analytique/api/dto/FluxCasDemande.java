package ca.vinaitsolution.pci.analytique.api.dto;

import java.time.LocalDate;
import java.util.UUID;

/** Paramètres du flux des cas (ST-45) : programme et période (au plus un an) obligatoires, installation facultative. */
public record FluxCasDemande(UUID programmeId, UUID installationId, LocalDate debut, LocalDate fin) {
}
