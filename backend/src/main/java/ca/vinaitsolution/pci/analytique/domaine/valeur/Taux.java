package ca.vinaitsolution.pci.analytique.domaine.valeur;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

/** Résultat d'un indicateur (CA-1) : numérateur, dénominateur, multiplicateur ; dénominateur nul : valeur non calculable. */
public record Taux(long numerateur, long denominateur, int multiplicateur) {

    public Optional<BigDecimal> valeur() {
        if (denominateur == 0) {
            return Optional.empty();
        }
        return Optional.of(BigDecimal.valueOf(numerateur).multiply(BigDecimal.valueOf(multiplicateur))
                .divide(BigDecimal.valueOf(denominateur), 2, RoundingMode.HALF_UP));
    }
}
