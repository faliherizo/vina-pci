package ca.vinaitsolution.pci.alerte.api.dto;

import java.util.Map;
import java.util.UUID;

public record CatalogueAlerteReponse(UUID id, String code, Map<String, String> libelles) {
}
