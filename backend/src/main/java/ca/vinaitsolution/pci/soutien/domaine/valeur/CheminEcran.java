package ca.vinaitsolution.pci.soutien.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

/** Chemin de la page où le problème est survenu : absolu, sans chaîne de requête ni fragment, au plus 300 caractères. */
public record CheminEcran(String valeur) {

    public static final int LONGUEUR_MAXIMALE = 300;
    static final String CHAMP = "ecran";
    static final String INVALIDE = "soutien.ecran-invalide";

    public CheminEcran {
        valeur = valeur == null ? "" : valeur.strip();
        boolean estValide = valeur.startsWith("/") && valeur.length() <= LONGUEUR_MAXIMALE && valeur.indexOf('?') < 0
                && valeur.indexOf('#') < 0;
        if (!estValide) {
            throw ValidationEchouee.surLeChamp(CHAMP, INVALIDE);
        }
    }
}
