package ca.vinaitsolution.pci.incident.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** Une consultation sensible vient d'être consignée : vérifier si son acteur dépasse le seuil. */
public record DetecterAccesAnormalCommande(LocataireId locataire, String acteur, String nature) {
}
