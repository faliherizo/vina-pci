package ca.vinaitsolution.pci.eclosion.application.vue;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Fiche d'une éclosion (CA-4) : ouverture, lieux et mesures, cas rattachés (ligne du temps), clôture, courbe épidémique et
 * version courante ; pour une éclosion reprise (ST-50), son système source. Aucun nom : les cas et patients sont désignés par
 * identifiant interne.
 */
public record EclosionDetailVue(EclosionVue resume, Signature ouverture, List<UUID> mesures, Suivi suivi, Optional<String> reprisDe) {

    public EclosionDetailVue {
        mesures = List.copyOf(mesures);
        Objects.requireNonNull(reprisDe, "reprisDe");
    }

    public record Signature(String auteur, Instant le) {
    }

    public record Suivi(List<CasRattacheVue> cas, Optional<Signature> cloture, List<PointCourbeVue> courbe, int version) {

        public Suivi {
            cas = List.copyOf(cas);
            courbe = List.copyOf(courbe);
        }
    }

    /** Cas rattaché : ce que surveillance en dit aujourd'hui (vide s'il n'est plus lisible) et la trace du rattachement. */
    public record CasRattacheVue(UUID casId, Optional<CasObserveVue> observe, String justification, Signature rattachement) {
    }

    public record CasObserveVue(UUID patientId, UUID programmeId, Optional<UUID> installationId, LocalDate debut) {
    }

    public record PointCourbeVue(LocalDate jour, long nombre) {
    }
}
