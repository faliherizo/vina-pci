package ca.vinaitsolution.pci.soutien.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

/** Titre d'un billet : 1 à 120 caractères. */
public record TitreBillet(String valeur) {

    public static final int LONGUEUR_MAXIMALE = 120;
    static final String CHAMP = "titre";

    public TitreBillet {
        valeur = valeur == null ? "" : valeur.strip();
        if (valeur.isEmpty()) {
            throw ValidationEchouee.surLeChamp(CHAMP, "soutien.titre-requis");
        }
        if (valeur.length() > LONGUEUR_MAXIMALE) {
            throw ValidationEchouee.surLeChamp(CHAMP, "soutien.titre-trop-long");
        }
    }

    /** Le texte saisi par l'utilisateur ne doit jamais aboutir dans un journal (normes §3.4). */
    @Override
    public String toString() {
        return "TitreBillet[" + valeur.length() + " caractères]";
    }
}
