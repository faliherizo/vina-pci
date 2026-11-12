package ca.vinaitsolution.pci.analytique.domaine.valeur;

import java.util.Objects;
import java.util.Set;

/**
 * Formule d'un indicateur (règle 1, Q-01) : cas du programme aux états retenus (aucun : tous) divisés par le dénominateur,
 * multipliés par le multiplicateur (1 à {@value #MULTIPLICATEUR_MAXIMAL}).
 */
public record Formule(ValeurRef programme, Set<ValeurRef> etats, Denominateur denominateur, int multiplicateur) {

    public static final int MULTIPLICATEUR_MAXIMAL = 100_000;

    public Formule {
        Objects.requireNonNull(programme, "programme");
        etats = Set.copyOf(Objects.requireNonNull(etats, "etats"));
        Objects.requireNonNull(denominateur, "denominateur");
        if (!estMultiplicateurValide(multiplicateur)) {
            throw new IllegalArgumentException("multiplicateur invalide");
        }
    }

    public static boolean estMultiplicateurValide(int multiplicateur) {
        return multiplicateur >= 1 && multiplicateur <= MULTIPLICATEUR_MAXIMAL;
    }
}
