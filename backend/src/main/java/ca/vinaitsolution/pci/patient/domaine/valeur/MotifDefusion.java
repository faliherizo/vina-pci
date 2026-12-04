package ca.vinaitsolution.pci.patient.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

/** Raison donnée par le pilote pour défaire une fusion ; conservée avec la fusion. */
public record MotifDefusion(String texte) {

    static final int LONGUEUR_MINIMALE = 5;
    static final int LONGUEUR_MAXIMALE = 500;
    public static final String INVALIDE = "patient.fusion.motif-invalide";

    public MotifDefusion {
        if (texte == null || texte.strip().length() < LONGUEUR_MINIMALE || texte.length() > LONGUEUR_MAXIMALE) {
            throw ValidationEchouee.surLeChamp("motif", INVALIDE);
        }
        texte = texte.strip();
    }
}
