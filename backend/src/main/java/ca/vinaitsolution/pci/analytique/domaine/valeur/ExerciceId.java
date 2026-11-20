package ca.vinaitsolution.pci.analytique.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

/** Identifiant d'un exercice financier du tenant (ST-16 b). */
public record ExerciceId(UUID valeur) {

    public ExerciceId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
