package ca.vinaitsolution.pci.surveillance.api.dto;

import java.util.Map;
import java.util.UUID;

public record NouvelleDefinitionDemande(String code, Map<String, String> libelles, UUID programmeId) {
}
