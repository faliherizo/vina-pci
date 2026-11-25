package ca.vinaitsolution.pci.identite.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.domaine.valeur.IdentiteExterneId;
import ca.vinaitsolution.pci.identite.domaine.valeur.UtilisateurId;

public record DetacherIdentiteCommande(LocataireId locataire, UtilisateurId utilisateur, IdentiteExterneId identite) {
}
