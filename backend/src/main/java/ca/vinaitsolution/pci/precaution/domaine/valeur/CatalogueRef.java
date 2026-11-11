package ca.vinaitsolution.pci.precaution.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

/** Catalogue du tenant désigné pour un rôle des précautions ; aucun nom n'est figé (ADR 0005). */
public record CatalogueRef(UUID valeur) {

    public CatalogueRef {
        Objects.requireNonNull(valeur, "valeur");
    }
}
