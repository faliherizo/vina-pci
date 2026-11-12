package ca.vinaitsolution.pci.analytique.api.dto;

import java.util.Map;
import java.util.UUID;

/** Valeur proposée aux formules. */
public record ValeurAnalytiqueReponse(UUID id, String code, Map<String, String> libelles, boolean estEnVigueur) {
}
