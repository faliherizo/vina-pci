package ca.vinaitsolution.pci.identite.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.domaine.valeur.UtilisateurId;

public record InviterUtilisateurCommande(LocataireId locataire, UtilisateurId utilisateur) {
}
