package ca.vinaitsolution.pci.analytique.domaine.valeur;

import java.util.Objects;

/** Période numérotée d'un exercice financier (1 à n, dans l'ordre chronologique). */
public record PeriodeFinanciere(int numero, BornesPeriode bornes) {

    public PeriodeFinanciere {
        Objects.requireNonNull(bornes, "bornes");
    }
}
