package ca.vinaitsolution.pci.mortalite.domaine.valeur;

import java.util.Arrays;
import java.util.Optional;

/** Lien du décès avec l'infection, selon la revue de mortalité (H-3, ADR 0034) : classification, pas une liste du tenant. */
public enum Imputabilite {
    ATTRIBUABLE,
    CONTRIBUTIVE,
    NON_LIEE,
    INDETERMINEE;

    /** La valeur de ce nom exact, s'il en est une. */
    public static Optional<Imputabilite> parNom(String nom) {
        return Arrays.stream(values()).filter(valeur -> valeur.name().equals(nom)).findFirst();
    }
}
