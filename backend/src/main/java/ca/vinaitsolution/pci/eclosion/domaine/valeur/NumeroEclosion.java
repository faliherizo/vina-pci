package ca.vinaitsolution.pci.eclosion.domaine.valeur;

import java.util.Objects;
import java.util.regex.Pattern;

/** Numéro d'éclosion saisi selon la convention de l'équipe PCI (règle 4) : unique dans le tenant, aucun format figé. */
public record NumeroEclosion(String valeur) {

    private static final Pattern FORME = Pattern.compile("[A-Za-z0-9._-]{1,30}");

    public NumeroEclosion {
        Objects.requireNonNull(valeur, "valeur");
        if (!estValide(valeur)) {
            throw new IllegalArgumentException("numéro d'éclosion invalide");
        }
    }

    public static boolean estValide(String texte) {
        return FORME.matcher(texte).matches();
    }
}
