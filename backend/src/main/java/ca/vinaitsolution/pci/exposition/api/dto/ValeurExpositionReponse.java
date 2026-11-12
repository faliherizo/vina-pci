package ca.vinaitsolution.pci.exposition.api.dto;

import java.util.Map;
import java.util.UUID;

/** Type d'exposition du catalogue désigné. */
public record ValeurExpositionReponse(UUID id, String code, Map<String, String> libelles, boolean estEnVigueur) {
}
