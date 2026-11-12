package ca.vinaitsolution.pci.eclosion.domaine.valeur;

import java.util.Objects;

/** Règle de signal du tenant (règle 6) : au moins {@code seuil} cas du programme dans une fenêtre de {@code fenetreJours}. */
public record RegleSignal(ValeurRef programme, int seuil, int fenetreJours) {

    public static final int SEUIL_MINIMAL = 2;
    public static final int SEUIL_MAXIMAL = 50;
    public static final int FENETRE_MAXIMALE = 14;

    public RegleSignal {
        Objects.requireNonNull(programme, "programme");
        if (!estSeuilValide(seuil) || !estFenetreValide(fenetreJours)) {
            throw new IllegalArgumentException("règle de signal invalide");
        }
    }

    public static boolean estSeuilValide(int seuil) {
        return seuil >= SEUIL_MINIMAL && seuil <= SEUIL_MAXIMAL;
    }

    public static boolean estFenetreValide(int fenetreJours) {
        return fenetreJours >= 1 && fenetreJours <= FENETRE_MAXIMALE;
    }
}
