package ca.vinaitsolution.pci.analytique.domaine.valeur;

import java.util.Objects;
import java.util.regex.Pattern;

/** Code d'un indicateur, unique dans le tenant (règle 5) : 1 à 40 minuscules, chiffres ou traits d'union. */
public record CodeIndicateur(String valeur) {

    private static final Pattern FORME = Pattern.compile("[a-z0-9-]{1,40}");

    public CodeIndicateur {
        Objects.requireNonNull(valeur, "valeur");
        if (!estValide(valeur)) {
            throw new IllegalArgumentException("code d'indicateur invalide");
        }
    }

    public static boolean estValide(String texte) {
        return FORME.matcher(texte).matches();
    }
}
