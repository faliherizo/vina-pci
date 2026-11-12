package ca.vinaitsolution.pci.retention.api.dto;

import java.util.Map;

/** Durées en jours par catégorie ; une catégorie absente n'a pas de durée. */
public record DureesDemande(Map<String, Integer> durees) {
}
