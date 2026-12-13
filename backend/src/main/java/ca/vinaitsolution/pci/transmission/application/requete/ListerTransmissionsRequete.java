package ca.vinaitsolution.pci.transmission.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Optional;

public record ListerTransmissionsRequete(LocataireId locataire, Optional<String> statut, Pagination pagination) {
}
