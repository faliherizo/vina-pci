package ca.vinaitsolution.pci.extraction.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Optional;

/** Émission d'une clé par la personne connectée : libellé obligatoire, durée en jours (30 par défaut). */
public record EmettreCleExtractionCommande(LocataireId locataire, Optional<String> libelle, Optional<Integer> joursValidite, Acteur auteur) {
}
