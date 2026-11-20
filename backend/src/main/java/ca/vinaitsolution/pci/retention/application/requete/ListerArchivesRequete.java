package ca.vinaitsolution.pci.retention.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Optional;

/** Archive du tenant, éventuellement filtrée par catégorie. */
public record ListerArchivesRequete(LocataireId locataire, Optional<String> categorie, Pagination pagination) {
}
