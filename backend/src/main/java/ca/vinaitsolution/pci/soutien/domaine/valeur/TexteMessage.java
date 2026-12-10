package ca.vinaitsolution.pci.soutien.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

/** Texte d'un message du fil : 1 à 4 000 caractères. */
public record TexteMessage(String valeur) {

    public static final int LONGUEUR_MAXIMALE = 4000;
    static final String CHAMP = "texte";

    public TexteMessage {
        valeur = valeur == null ? "" : valeur.strip();
        if (valeur.isEmpty()) {
            throw ValidationEchouee.surLeChamp(CHAMP, "soutien.texte-requis");
        }
        if (valeur.length() > LONGUEUR_MAXIMALE) {
            throw ValidationEchouee.surLeChamp(CHAMP, "soutien.texte-trop-long");
        }
    }

    /** Le texte saisi par l'utilisateur ne doit jamais aboutir dans un journal (normes §3.4). */
    @Override
    public String toString() {
        return "TexteMessage[" + valeur.length() + " caractères]";
    }
}
