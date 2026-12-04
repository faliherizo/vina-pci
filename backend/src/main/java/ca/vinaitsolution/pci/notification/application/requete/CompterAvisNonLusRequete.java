package ca.vinaitsolution.pci.notification.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** Nombre d'avis visibles que l'utilisateur de la requête n'a pas lus (ST-32, R-3). */
public record CompterAvisNonLusRequete(LocataireId locataire, Acteur lecteur) {
}
