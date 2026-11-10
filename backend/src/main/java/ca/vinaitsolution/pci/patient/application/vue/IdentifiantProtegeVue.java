package ca.vinaitsolution.pci.patient.application.vue;

import ca.vinaitsolution.pci.patient.domaine.valeur.TypeIdentifiantRef;
import ca.vinaitsolution.pci.patient.domaine.valeur.ValeurChiffree;

/** Valeur chiffrée d'un identifiant et son type, lue pour un démasquage autorisé. */
public record IdentifiantProtegeVue(TypeIdentifiantRef type, ValeurChiffree valeur) {
}
