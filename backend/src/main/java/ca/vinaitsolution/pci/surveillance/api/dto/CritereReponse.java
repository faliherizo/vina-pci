package ca.vinaitsolution.pci.surveillance.api.dto;

import java.util.List;
import java.util.UUID;

public record CritereReponse(String type, List<UUID> valeurs, Integer heures, Integer heuresRetrait) {
}
