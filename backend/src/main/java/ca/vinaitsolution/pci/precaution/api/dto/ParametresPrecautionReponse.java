package ca.vinaitsolution.pci.precaution.api.dto;

import java.util.List;
import java.util.UUID;

/** Catalogues désignés (null : aucun), catalogues du tenant à désigner, valeurs des catalogues désignés. */
public record ParametresPrecautionReponse(UUID catalogueTypesId, UUID catalogueMotifsId, UUID catalogueMotifsLeveeId,
                                          List<CataloguePrecautionReponse> catalogues, List<ValeurPrecautionReponse> types,
                                          List<ValeurPrecautionReponse> motifs, List<ValeurPrecautionReponse> motifsLevee) {
}
