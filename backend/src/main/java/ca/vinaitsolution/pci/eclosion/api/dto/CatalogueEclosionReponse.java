package ca.vinaitsolution.pci.eclosion.api.dto;

import java.util.Map;
import java.util.UUID;

/** Catalogue du tenant pouvant être désigné. */
public record CatalogueEclosionReponse(UUID id, String code, Map<String, String> libelles) {
}
