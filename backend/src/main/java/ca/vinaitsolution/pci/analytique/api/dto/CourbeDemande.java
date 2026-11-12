package ca.vinaitsolution.pci.analytique.api.dto;

import java.time.LocalDate;
import java.util.UUID;

/** Paramètres de requête de la courbe (CA-4) : programme, installation (vide : toute la portée), période, granularité. */
public record CourbeDemande(UUID programmeId, UUID installationId, LocalDate debut, LocalDate fin, String granularite) {
}
