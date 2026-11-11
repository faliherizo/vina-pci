package ca.vinaitsolution.pci.organisation.api.dto;

import java.util.Map;
import java.util.UUID;

public record CatalogueDisponibleReponse(UUID id, String code, Map<String, String> libelles) {
}
