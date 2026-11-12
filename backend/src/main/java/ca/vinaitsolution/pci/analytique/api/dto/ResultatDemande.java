package ca.vinaitsolution.pci.analytique.api.dto;

import java.time.LocalDate;
import java.util.UUID;

/** Paramètres de requête d'un résultat d'indicateur (CA-1) et de son export : installation, période, format d'export. */
public record ResultatDemande(UUID installationId, LocalDate debut, LocalDate fin, String format) {
}
