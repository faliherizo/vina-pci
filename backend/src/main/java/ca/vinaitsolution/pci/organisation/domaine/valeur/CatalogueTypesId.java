package ca.vinaitsolution.pci.organisation.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

/**
 * Catalogue du module referentiel que le tenant a désigné pour un rôle de sa structure : types d'installation (MT-04), clientèles
 * des unités (ST-36 b) ; référence logique.
 */
public record CatalogueTypesId(UUID valeur) {

    public CatalogueTypesId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
