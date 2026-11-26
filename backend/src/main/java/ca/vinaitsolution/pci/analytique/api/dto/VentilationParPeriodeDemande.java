package ca.vinaitsolution.pci.analytique.api.dto;

import java.util.UUID;

/** Paramètres d'un taux ventilé croisé avec les périodes financières (ST-27) : installation, axe, exercice. */
public record VentilationParPeriodeDemande(UUID installationId, String axe, UUID exerciceId) {
}
