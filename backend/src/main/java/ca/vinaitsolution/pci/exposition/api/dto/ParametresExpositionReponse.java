package ca.vinaitsolution.pci.exposition.api.dto;

import java.util.List;
import java.util.UUID;

/** Catalogue désigné, types et modes (ST-03 bis). */
public record ParametresExpositionReponse(UUID catalogueTypesId, List<CatalogueExpositionReponse> catalogues, List<ValeurExpositionReponse> types,
                                          List<DenombrementReponse> denombrements) {
}
