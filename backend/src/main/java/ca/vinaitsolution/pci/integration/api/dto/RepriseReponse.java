package ca.vinaitsolution.pci.integration.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Rapport d'une reprise (ST-47) : nature, moment, portée appliquée (ST-52 : {@code depuis} absente pour une reprise antérieure,
 * {@code agents} vide pour tous), volumes ({@code horsProfondeur} : lignes hors de la portée) et taux de rejet en pour cent.
 */
public record RepriseReponse(UUID id, String nature, Instant chargeLe, LocalDate depuis, List<String> agents, int lues, int reprises,
                             int horsProfondeur, int doublons, int rejetees, BigDecimal tauxRejet) {
}
