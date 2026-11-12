package ca.vinaitsolution.pci.surveillance.api.dto;

import java.util.Map;
import java.util.UUID;

public record ValeurSurveillanceReponse(UUID id, String code, Map<String, String> libelles, boolean estEnVigueur) {
}
