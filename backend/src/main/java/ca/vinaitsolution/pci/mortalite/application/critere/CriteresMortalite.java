package ca.vinaitsolution.pci.mortalite.application.critere;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/** Critères du rapport de mortalité : période requise, installation facultative, page. */
public record CriteresMortalite(Optional<LocalDate> debut, Optional<LocalDate> fin, Optional<UUID> installation, Pagination pagination) {
}
