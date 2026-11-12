package ca.vinaitsolution.pci.exposition.domaine.valeur;

import java.util.Objects;

/** Dénominateur d'un type d'exposition selon son mode : jours-exposition ou nombre d'expositions (règle 4). */
public record Denominateur(ValeurRef type, ModeDenombrement mode, long valeur) {

    public Denominateur {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(mode, "mode");
    }
}
