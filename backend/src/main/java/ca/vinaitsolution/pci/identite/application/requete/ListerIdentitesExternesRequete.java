package ca.vinaitsolution.pci.identite.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.domaine.valeur.UtilisateurId;

public record ListerIdentitesExternesRequete(LocataireId locataire, UtilisateurId utilisateur) {
}
