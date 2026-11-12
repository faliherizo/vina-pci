package ca.vinaitsolution.pci.exposition.api.dto;

import java.util.Map;
import java.util.UUID;

/** Catalogue du tenant pouvant être désigné. */
public record CatalogueExpositionReponse(UUID id, String code, Map<String, String> libelles) {
}
