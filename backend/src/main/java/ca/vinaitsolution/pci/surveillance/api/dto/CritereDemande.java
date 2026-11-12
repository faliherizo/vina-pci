package ca.vinaitsolution.pci.surveillance.api.dto;

import java.util.List;
import java.util.UUID;

/** {@code type} : ORGANISME, SPECIMEN ou DELAI_ADMISSION ; tout autre est refusé (400). */
public record CritereDemande(String type, List<UUID> valeurs, Integer heures, Integer heuresRetrait) {
}
