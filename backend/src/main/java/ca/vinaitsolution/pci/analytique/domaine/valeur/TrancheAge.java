package ca.vinaitsolution.pci.analytique.domaine.valeur;

import java.util.Optional;

/**
 * Tranche d'âge (ST-36 b) : de {@code minimum} à {@code maximum} ans révolus inclus, ou ouverte ({@code maximum} vide). Clé triable
 * (minimum sur trois chiffres) et code lisible ({@code 18-64}, {@code 65+}), indépendant de la langue.
 */
public record TrancheAge(int minimum, Optional<Integer> maximum) {

    public String cle() {
        return String.format("%03d", minimum);
    }

    public String code() {
        return maximum.map(fin -> minimum + "-" + fin).orElse(minimum + "+");
    }

    public boolean contient(int age) {
        return age >= minimum && maximum.map(fin -> age <= fin).orElse(true);
    }
}
