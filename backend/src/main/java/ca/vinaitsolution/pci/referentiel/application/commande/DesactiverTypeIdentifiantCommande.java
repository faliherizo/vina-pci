package ca.vinaitsolution.pci.referentiel.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.TypeIdentifiantId;

public record DesactiverTypeIdentifiantCommande(LocataireId locataire, TypeIdentifiantId type) {
}
