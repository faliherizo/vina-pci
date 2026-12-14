package ca.vinaitsolution.pci.referentiel.infrastructure.persistance.depot;

import org.springframework.stereotype.Component;

/** Les trois dépôts que lit la projection des catalogues : catalogues, valeurs et correspondances. */
@Component
public record DepotsCatalogue(CatalogueDepot catalogues, ValeurCatalogueDepot valeurs, CorrespondanceDepot correspondances) {
}
