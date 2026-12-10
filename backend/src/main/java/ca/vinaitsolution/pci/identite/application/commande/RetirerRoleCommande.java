package ca.vinaitsolution.pci.identite.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.domaine.valeur.RoleId;

/** Retrait d'un rôle que plus personne ne détient (ST-69). */
public record RetirerRoleCommande(LocataireId locataire, RoleId role) {
}
