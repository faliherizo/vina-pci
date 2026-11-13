package ca.vinaitsolution.pci.transmission.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.transmission.domaine.valeur.ChargeTransmission;

/** Une décision de cas vient d'être enregistrée : à transmettre si elle correspond au déclencheur du tenant. */
public record PreparerTransmissionCommande(LocataireId locataire, ChargeTransmission charge) {
}
