package ca.vinaitsolution.pci.identite.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public record InscrireUtilisateurCommande(LocataireId locataire, String sujet, String nomAffiche) {
}
