package ca.vinaitsolution.pci.analytique.api.dto;

import java.time.LocalDate;
import java.util.UUID;

/** Paramètres du flux d'un indicateur (ST-45) : installation et période, comme le résultat de l'indicateur. */
public record FluxIndicateurDemande(UUID installationId, LocalDate debut, LocalDate fin) {
}
