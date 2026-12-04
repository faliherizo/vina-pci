package ca.vinaitsolution.pci.notification.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** « Tout marquer comme lu » pour l'utilisateur de la requête (ST-32, R-3). */
public record ToutMarquerLuCommande(LocataireId locataire, Acteur lecteur) {
}
