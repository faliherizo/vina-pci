package ca.vinaitsolution.pci.exposition.application.vue;

import java.time.LocalDate;
import java.util.UUID;

/** Type d'exposition, installation et jours de début (bornes incluses) d'un dénombrement d'interventions (ST-21). */
public record PeriodeInterventionsVue(UUID typeId, UUID installationId, LocalDate debut, LocalDate fin) {
}
