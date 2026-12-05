package ca.vinaitsolution.pci.integration.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Rapport d'une reprise (ST-47) : nature, moment, volumes et taux de rejet en pour cent. */
public record RepriseReponse(UUID id, String nature, Instant chargeLe, int lues, int reprises, int horsProfondeur, int doublons,
                             int rejetees, BigDecimal tauxRejet) {
}
