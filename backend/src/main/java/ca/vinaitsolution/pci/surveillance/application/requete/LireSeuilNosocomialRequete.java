package ca.vinaitsolution.pci.surveillance.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** Seuil d'acquisition nosocomiale du tenant (ST-17). */
public record LireSeuilNosocomialRequete(LocataireId locataire) {
}
