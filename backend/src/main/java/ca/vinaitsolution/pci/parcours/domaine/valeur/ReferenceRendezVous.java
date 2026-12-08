package ca.vinaitsolution.pci.parcours.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.util.Objects;

/**
 * Identité d'un rendez-vous chez son système source (ST-51) : le système (ex. {@code ERDV}) et l'identifiant qu'il attribue
 * (SCH-2). Unique dans le tenant ; c'est par elle que les déplacements et annulations retrouvent le rendez-vous.
 */
public record ReferenceRendezVous(String systemeSource, String identifiant) {

    public static final String INVALIDE = "parcours.rendez-vous.reference-invalide";
    public static final int SYSTEME_MAXIMAL = 30;
    public static final int IDENTIFIANT_MAXIMAL = 50;

    public ReferenceRendezVous {
        Objects.requireNonNull(systemeSource, "systemeSource");
        Objects.requireNonNull(identifiant, "identifiant");
        if (estHorsBornes(systemeSource, SYSTEME_MAXIMAL) || estHorsBornes(identifiant, IDENTIFIANT_MAXIMAL)) {
            throw ValidationEchouee.surLeChamp("reference", INVALIDE);
        }
    }

    private static boolean estHorsBornes(String valeur, int longueur) {
        return valeur.isBlank() || valeur.length() > longueur;
    }
}
