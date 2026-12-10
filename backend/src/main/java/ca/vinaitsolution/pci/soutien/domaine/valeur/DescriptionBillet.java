package ca.vinaitsolution.pci.soutien.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

/** Description d'un billet : 1 à 4 000 caractères. */
public record DescriptionBillet(String valeur) {

    public static final int LONGUEUR_MAXIMALE = 4000;
    static final String CHAMP = "description";

    public DescriptionBillet {
        valeur = valeur == null ? "" : valeur.strip();
        if (valeur.isEmpty()) {
            throw ValidationEchouee.surLeChamp(CHAMP, "soutien.description-requise");
        }
        if (valeur.length() > LONGUEUR_MAXIMALE) {
            throw ValidationEchouee.surLeChamp(CHAMP, "soutien.description-trop-longue");
        }
    }

    /** Le texte saisi par l'utilisateur ne doit jamais aboutir dans un journal (normes §3.4). */
    @Override
    public String toString() {
        return "DescriptionBillet[" + valeur.length() + " caractères]";
    }
}
