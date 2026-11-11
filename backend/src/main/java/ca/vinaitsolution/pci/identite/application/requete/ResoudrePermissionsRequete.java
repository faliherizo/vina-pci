package ca.vinaitsolution.pci.identite.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** Permissions de l'utilisateur de ce sujet dans le tenant, pour la requête en cours. */
public record ResoudrePermissionsRequete(LocataireId locataire, String sujet) {
}
