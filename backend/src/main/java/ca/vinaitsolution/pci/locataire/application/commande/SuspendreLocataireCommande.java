package ca.vinaitsolution.pci.locataire.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public record SuspendreLocataireCommande(LocataireId locataire, String motif) {
}
