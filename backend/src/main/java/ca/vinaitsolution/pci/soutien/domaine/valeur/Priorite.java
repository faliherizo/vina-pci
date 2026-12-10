package ca.vinaitsolution.pci.soutien.domaine.valeur;

import ca.vinaitsolution.pci.soutien.domaine.valeur.Delai.Unite;

/** Priorités et niveaux de services de l'annexe 5 du devis : délai de prise en charge, cible de résolution. */
public enum Priorite {
    P1(new Delai(4, Unite.HEURES), new Delai(1, Unite.JOURS_OUVRABLES)),
    P2(new Delai(1, Unite.JOURS_OUVRABLES), new Delai(2, Unite.JOURS_OUVRABLES)),
    P3(new Delai(2, Unite.JOURS_OUVRABLES), new Delai(4, Unite.JOURS_OUVRABLES)),
    P4(new Delai(5, Unite.JOURS_OUVRABLES), new Delai(10, Unite.JOURS_OUVRABLES));

    private final Delai priseEnCharge;
    private final Delai resolution;

    Priorite(Delai priseEnCharge, Delai resolution) {
        this.priseEnCharge = priseEnCharge;
        this.resolution = resolution;
    }

    public Delai priseEnCharge() {
        return priseEnCharge;
    }

    public Delai resolution() {
        return resolution;
    }
}
