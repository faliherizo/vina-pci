package ca.vinaitsolution.pci.identite.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Set;

public record CreerRoleCommande(LocataireId locataire, String code, String nom, Set<String> permissions) {
}
