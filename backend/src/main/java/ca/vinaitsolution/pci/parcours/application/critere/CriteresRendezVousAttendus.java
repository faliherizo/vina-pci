package ca.vinaitsolution.pci.parcours.application.critere;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Porteurs attendus (ST-51) : rendez-vous débutant à partir de ce jour, dans ces installations ({@code Optional.empty()} : tout le
 * tenant ; ensemble vide : aucune), page demandée.
 */
public record CriteresRendezVousAttendus(LocalDate aPartirDu, Optional<Set<UUID>> installations, Pagination pagination) {

    public CriteresRendezVousAttendus {
        Objects.requireNonNull(aPartirDu, "aPartirDu");
        installations = Objects.requireNonNull(installations, "installations").map(Set::copyOf);
        Objects.requireNonNull(pagination, "pagination");
    }
}
