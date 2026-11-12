package ca.vinaitsolution.pci.retention.api.dto;

/** Catégorie et bornes de durée, en jours. */
public record CategorieReponse(String nom, int minimum, int maximum) {
}
