package ca.vinaitsolution.pci.portabilite.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public record ExporterTenantCommande(LocataireId locataire, String motif, Acteur acteur) {
}
