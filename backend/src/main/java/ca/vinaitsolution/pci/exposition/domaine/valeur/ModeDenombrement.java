package ca.vinaitsolution.pci.exposition.domaine.valeur;

import java.util.Arrays;
import java.util.Optional;

/**
 * Stratégie de dénombrement d'un type d'exposition (règle 3) : jours-exposition (dispositifs) ou nombre d'expositions
 * (interventions, séances). L'association d'un type à un mode est une donnée du tenant.
 */
public enum ModeDenombrement {
    JOURS,
    EVENEMENTS;

    public static Optional<ModeDenombrement> parNom(String nom) {
        return Arrays.stream(values()).filter(mode -> mode.name().equals(nom)).findFirst();
    }
}
