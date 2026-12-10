package ca.vinaitsolution.pci.soutien.domaine.valeur;

/** Délai d'un niveau de service (annexe 5) : un nombre d'heures ou de jours ouvrables. */
public record Delai(int quantite, Unite unite) {

    /** Unité du délai. */
    public enum Unite {
        HEURES,
        JOURS_OUVRABLES
    }

    public Delai {
        if (quantite <= 0) {
            throw new IllegalArgumentException("Délai non positif");
        }
    }
}
