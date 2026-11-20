package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

/** Séjour du parcours au cours duquel le cas a été constaté (ST-16 b, règle 8 ; ADR 0027) : identifiant opaque, jamais chargé ici. */
public record SejourRef(UUID valeur) {

    public SejourRef {
        Objects.requireNonNull(valeur, "valeur");
    }
}
