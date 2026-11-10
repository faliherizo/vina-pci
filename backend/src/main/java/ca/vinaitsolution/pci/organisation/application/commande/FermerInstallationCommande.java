package ca.vinaitsolution.pci.organisation.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.InstallationId;

import java.time.LocalDate;

public record FermerInstallationCommande(LocataireId locataire, InstallationId installation, LocalDate date) {
}
