package ca.vinaitsolution.pci.analytique.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.util.Objects;

/** Nom d'un exercice financier (ex. « 2026-2027 ») : 1 à 40 caractères visibles, unique dans le tenant (ST-16 b, règle 11). */
public record NomExercice(String valeur) {

    public static final String INVALIDE = "analytique.exercice.nom-invalide";
    private static final int LONGUEUR_MAXIMALE = 40;

    public NomExercice {
        Objects.requireNonNull(valeur, "valeur");
        if (valeur.isBlank() || valeur.length() > LONGUEUR_MAXIMALE || !valeur.equals(valeur.strip())) {
            throw ValidationEchouee.surLeChamp("nom", INVALIDE);
        }
    }
}
