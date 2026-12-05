package ca.vinaitsolution.pci.integration.domaine.valeur;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Volumes d'une reprise (ST-47, CA-5) : lignes reprises, hors profondeur, doublons et rejetées. */
public record VolumesReprise(int reprises, int horsProfondeur, int doublons, int rejetees) {

    private static final BigDecimal CENT = BigDecimal.valueOf(100);
    private static final int DECIMALES = 2;

    public int lues() {
        return reprises + horsProfondeur + doublons + rejetees;
    }

    /** Taux de rejet en pour cent, au centième ; 0 pour un fichier sans ligne. */
    public BigDecimal tauxRejet() {
        return lues() == 0 ? BigDecimal.ZERO.setScale(DECIMALES)
                : BigDecimal.valueOf(rejetees).multiply(CENT).divide(BigDecimal.valueOf(lues()), DECIMALES, RoundingMode.HALF_UP);
    }
}
