package ca.vinaitsolution.pci.extraction.application.vue;

import ca.vinaitsolution.pci.extraction.domaine.valeur.EtatCle;

/** Clé de la liste et son état à l'instant de la lecture. */
public record EtatCleExtractionVue(CleExtractionVue cle, EtatCle etat) {
}
