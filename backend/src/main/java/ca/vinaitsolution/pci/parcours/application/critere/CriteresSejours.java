package ca.vinaitsolution.pci.parcours.application.critere;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Liste des séjours d'une installation admis dans une période (ST-16 a, règle 6) : filtres facultatifs par code de spécialité, code du
 * médecin traitant et durée en jours ; tri sur liste blanche ; page bornée. La durée d'un séjour en cours court jusqu'à {@code maintenant}.
 */
public record CriteresSejours(UUID installation, Periode periode, Filtres filtres, Tri tri, Pagination pagination, LocalDateTime maintenant) {

    public CriteresSejours {
        Objects.requireNonNull(installation, "installation");
        Objects.requireNonNull(periode, "periode");
        Objects.requireNonNull(filtres, "filtres");
        Objects.requireNonNull(tri, "tri");
        Objects.requireNonNull(pagination, "pagination");
        Objects.requireNonNull(maintenant, "maintenant");
    }

    /** Jours d'admission, bornes incluses. */
    public record Periode(LocalDate debut, LocalDate fin) {
    }

    public record Filtres(Optional<String> specialite, Optional<String> medecin, Optional<Integer> dureeMinimale,
                          Optional<Integer> dureeMaximale) {
    }

    public record Tri(ChampTriSejour champ, boolean estDescendant) {
    }
}
