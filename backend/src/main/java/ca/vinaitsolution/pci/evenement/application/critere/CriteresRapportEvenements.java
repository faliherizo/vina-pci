package ca.vinaitsolution.pci.evenement.application.critere;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/** Rapport demandé (ST-19) : formulaire, champ de répartition, installation, jours des événements (bornes incluses), page du détail. */
public record CriteresRapportEvenements(UUID formulaire, String champ, UUID installation, LocalDate debut, LocalDate fin, Pagination pagination) {

    public CriteresRapportEvenements {
        Objects.requireNonNull(formulaire, "formulaire");
        Objects.requireNonNull(champ, "champ");
        Objects.requireNonNull(installation, "installation");
        Objects.requireNonNull(debut, "debut");
        Objects.requireNonNull(fin, "fin");
        Objects.requireNonNull(pagination, "pagination");
    }
}
