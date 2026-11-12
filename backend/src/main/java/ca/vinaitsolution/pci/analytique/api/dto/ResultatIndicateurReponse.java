package ca.vinaitsolution.pci.analytique.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/** Résultat (CA-1) ; {@code valeur} nulle : dénominateur nul, non calculable. */
public record ResultatIndicateurReponse(IndicateurReponse indicateur, UUID installationId, LocalDate debut, LocalDate fin, long numerateur,
                                        long denominateur, BigDecimal valeur) {
}
