package ca.vinaitsolution.pci.identite.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.domaine.valeur.UtilisateurId;

/** Rattachement d'une identité du fournisseur du tenant à un compte, par l'administrateur. */
public record RattacherIdentiteCommande(LocataireId locataire, UtilisateurId utilisateur, String sujetExterne) {
}
