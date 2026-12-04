package ca.vinaitsolution.pci.notification.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.notification.domaine.valeur.AvisId;

/** Lecture d'un avis par l'utilisateur de la requête (ST-32, R-3). */
public record MarquerAvisLuCommande(LocataireId locataire, Acteur lecteur, AvisId avis) {
}
