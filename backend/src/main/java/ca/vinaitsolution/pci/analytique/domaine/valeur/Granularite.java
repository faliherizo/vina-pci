package ca.vinaitsolution.pci.analytique.domaine.valeur;

import java.util.Arrays;
import java.util.Optional;

/** Pas de la courbe épidémique (règle 6) : jour ou semaine (la première semaine commence au premier jour de la période). */
public enum Granularite {
    JOUR(1),
    SEMAINE(7);

    private final int jours;

    Granularite(int jours) {
        this.jours = jours;
    }

    public int jours() {
        return jours;
    }

    public static Optional<Granularite> parNom(String nom) {
        return Arrays.stream(values()).filter(granularite -> granularite.name().equals(nom)).findFirst();
    }
}
