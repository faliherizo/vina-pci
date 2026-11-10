package ca.vinaitsolution.pci.organisation.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.InstallationId;

public record ListerUnitesRequete(LocataireId locataire, InstallationId installation) {
}
