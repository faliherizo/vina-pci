package ca.vinaitsolution.pci.transmission.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Optional;

/** File des transmissions du tenant, filtrable sur un statut et une destination reçus en texte (ST-76). */
public record ListerTransmissionsRequete(LocataireId locataire, Optional<String> statut, Optional<String> destination, Pagination pagination) {
}
