package ca.vinaitsolution.pci.extraction.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

/** Nom donné par la personne à sa clé (« Classeur des taux mensuels ») pour la reconnaître et la révoquer : 1 à 80 caractères. */
public record LibelleCle(String valeur) {

    public static final int LONGUEUR_MAXIMALE = 80;
    public static final String INVALIDE = "extraction.libelle-invalide";

    public LibelleCle {
        if (valeur == null || valeur.isBlank() || valeur.strip().length() > LONGUEUR_MAXIMALE) {
            throw ValidationEchouee.surLeChamp("libelle", INVALIDE);
        }
        valeur = valeur.strip();
    }
}
