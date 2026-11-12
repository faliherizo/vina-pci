package ca.vinaitsolution.pci.retention.api.dto;

import java.util.List;
import java.util.Map;

/** Durées fixées et catégories proposées avec leurs bornes. */
public record DureesReponse(Map<String, Integer> durees, List<CategorieReponse> categories) {
}
