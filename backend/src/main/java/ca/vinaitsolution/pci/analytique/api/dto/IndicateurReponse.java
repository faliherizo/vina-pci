package ca.vinaitsolution.pci.analytique.api.dto;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Indicateur : définition et version (règle 1). */
public record IndicateurReponse(UUID id, String code, Map<String, String> libelles, UUID programmeId, List<UUID> etats, String denominateur,
                                 UUID typeExpositionId, int multiplicateur, int version) {
}
