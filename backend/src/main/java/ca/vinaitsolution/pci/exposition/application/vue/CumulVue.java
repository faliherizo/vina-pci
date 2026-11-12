package ca.vinaitsolution.pci.exposition.application.vue;

import java.util.UUID;

/** Cumuls d'un type sur une période, calculés par la lecture (règle 4). */
public record CumulVue(UUID typeId, long jours, long debuts) {
}
