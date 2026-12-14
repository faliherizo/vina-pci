package ca.vinaitsolution.pci.referentiel.infrastructure.persistance.depot;

import org.springframework.stereotype.Component;

/** Dépôt de lecture des catalogues : réunit les dépôts des catalogues, des valeurs et des correspondances. */
@Component
public record LectureCataloguesDepot(CatalogueDepot catalogues, ValeurCatalogueDepot valeurs, CorrespondanceDepot correspondances) {
}
