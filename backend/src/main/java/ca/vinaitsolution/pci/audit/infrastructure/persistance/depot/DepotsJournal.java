package ca.vinaitsolution.pci.audit.infrastructure.persistance.depot;

import org.springframework.stereotype.Component;

/** Les deux dépôts qu'écrit le journal de configuration : tête de chaîne et entrées. */
@Component
public record DepotsJournal(TeteJournalConfigurationDepot tetes, EntreeJournalConfigurationDepot entrees) {
}
