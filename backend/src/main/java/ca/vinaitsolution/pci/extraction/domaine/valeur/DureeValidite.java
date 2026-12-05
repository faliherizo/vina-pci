package ca.vinaitsolution.pci.extraction.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.time.Duration;
import java.time.Instant;

/**
 * Durée de validité d'une clé, en jours (ADR 0049) : bornée pour qu'une clé oubliée dans un classeur partagé cesse d'ouvrir l'accès.
 * Trente jours par défaut, quatre-vingt-dix au plus.
 */
public record DureeValidite(int jours) {

    public static final int PAR_DEFAUT = 30;
    public static final int MAXIMUM = 90;
    public static final String INVALIDE = "extraction.duree-invalide";

    public DureeValidite {
        if (jours < 1 || jours > MAXIMUM) {
            throw ValidationEchouee.surLeChamp("joursValidite", INVALIDE);
        }
    }

    public static DureeValidite parDefaut() {
        return new DureeValidite(PAR_DEFAUT);
    }

    public Instant echeance(Instant depart) {
        return depart.plus(Duration.ofDays(jours));
    }
}
