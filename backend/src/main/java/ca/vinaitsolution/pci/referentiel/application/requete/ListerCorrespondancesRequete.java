package ca.vinaitsolution.pci.referentiel.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CatalogueId;

import java.time.LocalDate;
import java.util.Optional;

/** Sans date, toutes les correspondances (historique compris) ; avec une date, celles en vigueur ce jour-là. */
public record ListerCorrespondancesRequete(LocataireId locataire, CatalogueId catalogue,
                                           Optional<LocalDate> enVigueurLe, Pagination pagination) {
}
