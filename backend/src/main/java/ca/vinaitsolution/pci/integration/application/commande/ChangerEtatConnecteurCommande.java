package ca.vinaitsolution.pci.integration.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.domaine.valeur.ConnecteurId;

/** Désactivation ({@code actif = false}) ou réactivation d'un connecteur. */
public record ChangerEtatConnecteurCommande(LocataireId locataire, ConnecteurId connecteur, boolean actif) {
}
