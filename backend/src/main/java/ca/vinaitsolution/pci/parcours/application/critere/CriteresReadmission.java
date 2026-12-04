package ca.vinaitsolution.pci.parcours.application.critere;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.parcours.application.vue.TypeAdmissionVue;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Réadmissions demandées (ST-18) : installation des séjours index, jours de sortie (bornes incluses), délai en jours, page du détail ;
 * types d'admission que le tenant tient pour programmés (ST-33) : une admission de retour de l'un de ces types n'est pas une
 * réadmission. Ensemble vide : aucune exclusion.
 */
public record CriteresReadmission(UUID installation, LocalDate debut, LocalDate fin, int delaiJours, Pagination pagination,
                                  Set<TypeAdmissionVue> programmees) {

    public CriteresReadmission {
        Objects.requireNonNull(installation, "installation");
        Objects.requireNonNull(debut, "debut");
        Objects.requireNonNull(fin, "fin");
        Objects.requireNonNull(pagination, "pagination");
        programmees = Set.copyOf(programmees);
    }
}
