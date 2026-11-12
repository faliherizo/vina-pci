package ca.vinaitsolution.pci.retention.domaine.valeur;

import java.util.Arrays;
import java.util.Optional;

/**
 * Catégories de traces soumises à rétention (MT-08 b) : stratégies du code, chacune avec ses bornes de durée en jours. Une catégorie
 * de preuve garde au moins un an. Toute nouvelle catégorie exige aussi sa branche dans {@code retention.purger} (ADR 0015).
 */
public enum CategorieRetention {
    TRACES_MESSAGES(30, 3650),
    NOTIFICATIONS(30, 3650),
    CONSULTATIONS_SENSIBLES(365, 3650);

    private final int minimum;
    private final int maximum;

    CategorieRetention(int minimum, int maximum) {
        this.minimum = minimum;
        this.maximum = maximum;
    }

    public int minimum() {
        return minimum;
    }

    public int maximum() {
        return maximum;
    }

    public boolean admet(int jours) {
        return jours >= minimum && jours <= maximum;
    }

    public static Optional<CategorieRetention> parNom(String nom) {
        return Arrays.stream(values()).filter(categorie -> categorie.name().equals(nom)).findFirst();
    }
}
