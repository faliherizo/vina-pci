package ca.vinaitsolution.pci.surveillance.api.dto;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public record DefinitionReponse(UUID id, String code, Map<String, String> libelles, UUID programmeId,
                                List<VersionReponse> versions) {
}
