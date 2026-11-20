package ca.vinaitsolution.pci.analytique.api.dto;

import java.time.LocalDate;
import java.util.UUID;

/** Paramètres d'un taux ventilé (ST-16 b) : installation, période (axes du séjour), axe, exercice (axe période financière). */
public record ResultatVentileDemande(UUID installationId, LocalDate debut, LocalDate fin, String axe, UUID exerciceId) {
}
