package ca.vinaitsolution.pci.mortalite.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

/**
 * Raison du décès (A.4.8), texte borné tant qu'aucune nomenclature n'est confirmée (H-4, Q-74). C'est un renseignement de santé :
 * il n'apparaît dans aucun journal ni {@code toString()}.
 */
public record Cause(String texte) {

    public static final int LONGUEUR_MAXIMALE = 250;
    public static final String REQUISE = "mortalite.cause-requise";
    public static final String TROP_LONGUE = "mortalite.cause-trop-longue";

    public Cause {
        if (texte == null || texte.isBlank()) {
            throw ValidationEchouee.surLeChamp("cause", REQUISE);
        }
        texte = texte.strip();
        if (texte.length() > LONGUEUR_MAXIMALE) {
            throw ValidationEchouee.surLeChamp("cause", TROP_LONGUE);
        }
    }

    @Override
    public String toString() {
        return "Cause[***]";
    }
}
