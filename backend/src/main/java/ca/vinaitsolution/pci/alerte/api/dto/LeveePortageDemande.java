package ca.vinaitsolution.pci.alerte.api.dto;

import java.time.LocalDate;
import java.util.UUID;

public record LeveePortageDemande(LocalDate fin, UUID motifFinId) {
}
