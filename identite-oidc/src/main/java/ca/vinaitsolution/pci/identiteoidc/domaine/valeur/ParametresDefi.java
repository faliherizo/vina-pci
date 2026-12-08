package ca.vinaitsolution.pci.identiteoidc.domaine.valeur;

import ca.vinaitsolution.pci.identiteoidc.domaine.exception.ParametresDefiInvalidesException;

import java.time.Duration;

/**
 * Réglages du défi, lus dans la configuration de l'authentificateur du royaume.
 *
 * @param borne    plus grand nombre secret possible : le navigateur calcule en moyenne {@code borne / 2} empreintes
 * @param validite durée pendant laquelle un défi émis reste acceptable
 */
public record ParametresDefi(int borne, Duration validite) {

    /** ~50 000 empreintes en moyenne : environ une demi-seconde sur un poste ordinaire. */
    public static final int BORNE_PAR_DEFAUT = 100_000;
    public static final int BORNE_MINIMALE = 1_000;
    public static final int BORNE_MAXIMALE = 10_000_000;
    /** Laisse le temps de saisir l'identifiant et le mot de passe sans relancer le défi. */
    public static final int VALIDITE_PAR_DEFAUT_SECONDES = 600;
    public static final int VALIDITE_MINIMALE_SECONDES = 30;
    public static final int VALIDITE_MAXIMALE_SECONDES = 3_600;

    public ParametresDefi {
        if (validite == null) {
            throw new ParametresDefiInvalidesException("defi.validite.absente", "Durée de validité absente");
        }
        verifierBornes(borne, BORNE_MINIMALE, BORNE_MAXIMALE, "defi.borne.hors-limites");
        verifierBornes(validite.toSeconds(), VALIDITE_MINIMALE_SECONDES, VALIDITE_MAXIMALE_SECONDES, "defi.validite.hors-limites");
    }

    /** Réglages par défaut, quand le royaume ne configure pas l'authentificateur. */
    public static ParametresDefi parDefaut() {
        return new ParametresDefi(BORNE_PAR_DEFAUT, Duration.ofSeconds(VALIDITE_PAR_DEFAUT_SECONDES));
    }

    /**
     * Lit les réglages tels que saisis dans la console d'administration ; une valeur absente ou vide prend sa valeur par défaut.
     *
     * @throws ParametresDefiInvalidesException valeur non entière ou hors limites
     */
    public static ParametresDefi lire(String borne, String validiteSecondes) {
        int borneLue = entier(borne, BORNE_PAR_DEFAUT, "defi.borne.illisible");
        int validiteLue = entier(validiteSecondes, VALIDITE_PAR_DEFAUT_SECONDES, "defi.validite.illisible");
        return new ParametresDefi(borneLue, Duration.ofSeconds(validiteLue));
    }

    private static int entier(String valeur, int parDefaut, String code) {
        if (valeur == null || valeur.isBlank()) {
            return parDefaut;
        }
        try {
            return Integer.parseInt(valeur.strip());
        } catch (NumberFormatException e) {
            throw new ParametresDefiInvalidesException(code, "Réglage du défi anti-robot non entier");
        }
    }

    private static void verifierBornes(long valeur, long minimum, long maximum, String code) {
        if (valeur < minimum || valeur > maximum) {
            throw new ParametresDefiInvalidesException(code,
                "Réglage du défi anti-robot hors limites [" + minimum + ", " + maximum + "]");
        }
    }
}
