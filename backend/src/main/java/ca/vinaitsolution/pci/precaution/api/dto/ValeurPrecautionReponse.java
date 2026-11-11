package ca.vinaitsolution.pci.precaution.api.dto;

import java.util.Map;
import java.util.UUID;

public record ValeurPrecautionReponse(UUID id, String code, Map<String, String> libelles, boolean estEnVigueur) {
}
