package ca.vinaitsolution.pci.integration.application.vue;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Rapport d'une reprise du système maison (ST-47, CA-5) : nature, moment, portée appliquée (ST-52), volumes et taux de rejet. */
public record RepriseVue(UUID id, String nature, Instant chargeLe, Portee portee, Volumes volumes, BigDecimal tauxRejet) {

    public RepriseVue {
        Objects.requireNonNull(portee, "portee");
    }

    /** Lignes lues, reprises, hors portée, doublons et rejetées. */
    public record Volumes(int lues, int reprises, int horsProfondeur, int doublons, int rejetees) {
    }

    /** Portée appliquée : date « depuis » (absente pour une reprise antérieure à ST-52) et codes d'agent retenus (aucun : tous). */
    public record Portee(Optional<LocalDate> depuis, List<String> agents) {

        public Portee {
            Objects.requireNonNull(depuis, "depuis");
            agents = List.copyOf(agents);
        }
    }
}
