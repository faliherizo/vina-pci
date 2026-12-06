package ca.vinaitsolution.pci.eclosion.domaine.valeur;

import java.util.Objects;

/**
 * Système source d'une éclosion reprise (ST-50) : le nom déclaré dans les correspondances de codes (MT-04), par exemple le système
 * maison. Non vide, au plus {@value #LONGUEUR_MAXIMALE} caractères : le module borne lui-même ce qu'il conserve.
 */
public record SystemeSource(String valeur) {

    public static final int LONGUEUR_MAXIMALE = 30;

    public SystemeSource {
        Objects.requireNonNull(valeur, "valeur");
        if (!estValide(valeur)) {
            throw new IllegalArgumentException("système source invalide");
        }
    }

    public static boolean estValide(String texte) {
        return !texte.isBlank() && texte.length() <= LONGUEUR_MAXIMALE;
    }
}
