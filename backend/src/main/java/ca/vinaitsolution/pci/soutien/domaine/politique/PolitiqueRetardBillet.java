package ca.vinaitsolution.pci.soutien.domaine.politique;

import ca.vinaitsolution.pci.soutien.domaine.valeur.Suivi;

import java.time.Instant;

/**
 * Retard au sens de l'annexe 5 : prise en charge attendue après son échéance, ou billet encore ouvert après l'échéance de
 * résolution. L'échéance « courante » est celle de l'étape où se trouve le billet.
 */
public final class PolitiqueRetardBillet {

    private PolitiqueRetardBillet() {
    }

    public static boolean estEnRetard(Suivi suivi, Instant maintenant) {
        boolean priseEnChargeEchue = suivi.jalons().prisEnChargeLe().isEmpty() && maintenant.isAfter(suivi.echeances().priseEnCharge());
        boolean resolutionEchue = suivi.statut().estOuvert() && maintenant.isAfter(suivi.echeances().resolution());
        return priseEnChargeEchue || resolutionEchue;
    }

    public static Instant echeanceCourante(Suivi suivi) {
        return suivi.jalons().prisEnChargeLe().isEmpty() ? suivi.echeances().priseEnCharge() : suivi.echeances().resolution();
    }
}
