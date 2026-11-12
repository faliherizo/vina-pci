package ca.vinaitsolution.pci.exposition.domaine.valeur;

import java.util.Objects;

/** Cumuls d'un type d'exposition sur une période : jours-exposition et nombre d'expositions commencées (règle 4). */
public record Cumul(ValeurRef type, long jours, long debuts) {

    public Cumul {
        Objects.requireNonNull(type, "type");
    }
}
