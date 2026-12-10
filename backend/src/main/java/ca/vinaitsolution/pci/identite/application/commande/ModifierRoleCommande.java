package ca.vinaitsolution.pci.identite.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.domaine.valeur.RoleId;

import java.util.Set;

/** Redéfinition d'un rôle par {@code demandeur} : nouveau nom et nouvelles permissions, code inchangé (ST-69). */
public record ModifierRoleCommande(LocataireId locataire, Acteur demandeur, RoleId role, String nom, Set<String> permissions) {
}
