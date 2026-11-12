package ca.vinaitsolution.pci.analytique.application.vue;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/** Demande d'export de la liste des cas (CA-2, CA-3) : périmètre, période, format, nominatif demandé et motif. */
public record DemandeExportCasVue(Optional<UUID> programme, Optional<UUID> installation, Optional<LocalDate> debut,
                                  Optional<LocalDate> fin, Optional<String> format, boolean estNominatif, Optional<String> motif) {
}
