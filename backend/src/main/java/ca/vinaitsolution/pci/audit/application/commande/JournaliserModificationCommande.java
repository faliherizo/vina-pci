package ca.vinaitsolution.pci.audit.application.commande;

import ca.vinaitsolution.pci.audit.domaine.valeur.Modification;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public record JournaliserModificationCommande(LocataireId locataire, Modification modification) {
}
