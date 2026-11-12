package ca.vinaitsolution.pci.evenement.api.dto;

import java.util.Map;
import java.util.UUID;

/** Valeur d'un champ de liste : identifiant, code, libellés. */
public record OptionReponse(UUID id, String code, Map<String, String> libelles) {
}
