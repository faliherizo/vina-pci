package ca.vinaitsolution.pci.integration.application.vue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Rapport d'une reprise du système maison (ST-47, CA-5) : nature, moment, volumes et taux de rejet. */
public record RepriseVue(UUID id, String nature, Instant chargeLe, Volumes volumes, BigDecimal tauxRejet) {

    /** Lignes lues, reprises, hors profondeur, doublons et rejetées. */
    public record Volumes(int lues, int reprises, int horsProfondeur, int doublons, int rejetees) {
    }
}
