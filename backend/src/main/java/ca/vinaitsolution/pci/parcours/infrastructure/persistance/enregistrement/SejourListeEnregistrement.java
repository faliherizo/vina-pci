package ca.vinaitsolution.pci.parcours.infrastructure.persistance.enregistrement;

import ca.vinaitsolution.pci.parcours.infrastructure.persistance.jpa.SejourJpa;

/** Ligne de la liste des séjours d'une installation : le séjour et sa durée en jours entiers, calculée par la base. */
public record SejourListeEnregistrement(SejourJpa sejour, long dureeJours) {
}
