package ca.vinaitsolution.pci.exposition.api.dto;

import java.util.List;
import java.util.UUID;

/**
 * Catalogue désigné, types et modes (ST-03 bis) ; catalogue des chirurgiens désigné dans le référentiel et ses valeurs, retirées
 * comprises pour nommer l'historique (ST-37).
 */
public record ParametresExpositionReponse(UUID catalogueTypesId, List<CatalogueExpositionReponse> catalogues, List<ValeurExpositionReponse> types,
                                          List<DenombrementReponse> denombrements, UUID catalogueChirurgiensId,
                                          List<ValeurExpositionReponse> chirurgiens) {
}
