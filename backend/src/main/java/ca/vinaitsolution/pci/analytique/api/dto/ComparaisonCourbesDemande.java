package ca.vinaitsolution.pci.analytique.api.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Paramètres de requête de la comparaison de courbes (ST-35) : programme, mode ({@code ANNEE_PRECEDENTE} ou {@code INSTALLATIONS}),
 * installations ({@code installationId} répété ; aucune : toute la portée, année précédente seulement), période et granularité.
 */
public record ComparaisonCourbesDemande(UUID programmeId, String mode, List<UUID> installationId, LocalDate debut, LocalDate fin,
                                        String granularite) {
}
