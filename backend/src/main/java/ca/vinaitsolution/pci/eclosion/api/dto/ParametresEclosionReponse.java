package ca.vinaitsolution.pci.eclosion.api.dto;

import java.util.List;
import java.util.UUID;

/** Catalogues désignés, valeurs proposées et règles de signal (ST-06). */
public record ParametresEclosionReponse(UUID catalogueCategoriesId, UUID catalogueAgentsId, UUID catalogueMesuresId,
                                        UUID catalogueProgrammesId, List<CatalogueEclosionReponse> catalogues,
                                        List<ValeurEclosionReponse> categories, List<ValeurEclosionReponse> agents,
                                        List<ValeurEclosionReponse> mesures, List<ValeurEclosionReponse> programmes,
                                        List<RegleSignalReponse> regles) {
}
