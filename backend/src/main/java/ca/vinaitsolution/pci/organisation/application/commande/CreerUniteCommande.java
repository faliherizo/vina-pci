package ca.vinaitsolution.pci.organisation.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.InstallationId;

public record CreerUniteCommande(LocataireId locataire, InstallationId installation, String code, String nom) {
}
