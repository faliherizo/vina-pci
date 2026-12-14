package ca.vinaitsolution.pci.audit.infrastructure.persistance.depot;

import org.springframework.stereotype.Component;

/** Dépôt du journal de configuration : réunit les dépôts de la tête de chaîne et des entrées. */
@Component
public record JournalConfigurationDepot(TeteJournalConfigurationDepot tetes, EntreeJournalConfigurationDepot entrees) {
}
