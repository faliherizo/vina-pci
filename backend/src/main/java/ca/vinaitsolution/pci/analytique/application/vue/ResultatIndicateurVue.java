package ca.vinaitsolution.pci.analytique.application.vue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/** Résultat d'un indicateur (CA-1) : définition, version, périmètre, période, numérateur, dénominateur ; valeur vide si non calculable. */
public record ResultatIndicateurVue(IndicateurVue indicateur, UUID installationId, LocalDate debut, LocalDate fin, Calcul calcul) {

    public record Calcul(long numerateur, long denominateur, Optional<BigDecimal> valeur) {
    }
}
