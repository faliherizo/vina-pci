package ca.vinaitsolution.pci.alerte.api.dto;

import java.util.List;
import java.util.UUID;

/** Catalogues désignés (nuls : aucun), catalogues à désigner et valeurs des catalogues désignés. */
public record ParametresAlerteReponse(UUID catalogueAgentsId, UUID catalogueMotifsFinId, List<CatalogueAlerteReponse> catalogues,
                                      List<ValeurAlerteReponse> agents, List<ValeurAlerteReponse> motifsFin) {
}
