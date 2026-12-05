package ca.vinaitsolution.pci.extraction.api.dto;

/** Émission d'une clé : libellé (1 à 80 caractères) et durée en jours (1 à 90, 30 si absente). */
public record CleExtractionDemande(String libelle, Integer joursValidite) {
}
