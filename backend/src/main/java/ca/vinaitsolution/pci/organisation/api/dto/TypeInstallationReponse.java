package ca.vinaitsolution.pci.organisation.api.dto;

import java.util.Map;
import java.util.UUID;

public record TypeInstallationReponse(UUID id, String code, Map<String, String> libelles, boolean estEnVigueur) {
}
