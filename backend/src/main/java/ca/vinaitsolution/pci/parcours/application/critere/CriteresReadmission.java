package ca.vinaitsolution.pci.parcours.application.critere;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/** Réadmissions demandées (ST-18) : installation des séjours index, jours de sortie (bornes incluses), délai en jours, page du détail. */
public record CriteresReadmission(UUID installation, LocalDate debut, LocalDate fin, int delaiJours, Pagination pagination) {

    public CriteresReadmission {
        Objects.requireNonNull(installation, "installation");
        Objects.requireNonNull(debut, "debut");
        Objects.requireNonNull(fin, "fin");
        Objects.requireNonNull(pagination, "pagination");
    }
}
