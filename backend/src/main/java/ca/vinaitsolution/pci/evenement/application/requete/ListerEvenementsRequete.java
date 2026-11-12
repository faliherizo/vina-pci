package ca.vinaitsolution.pci.evenement.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.UUID;

public record ListerEvenementsRequete(LocataireId locataire, UUID patient, Pagination pagination) {
}
