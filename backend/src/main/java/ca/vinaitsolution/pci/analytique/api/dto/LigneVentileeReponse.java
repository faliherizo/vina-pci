package ca.vinaitsolution.pci.analytique.api.dto;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Ligne d'un taux ventilé (ST-16 b) : clé stable, code reçu, nom reçu (médecin), libellés traduits (spécialité ; vides : non traduit),
 * période (axe période financière), numérateur, patients-jours et taux ({@code valeur} nulle : non calculable).
 */
public record LigneVentileeReponse(String cle, String code, String nom, Map<String, String> libelles, PeriodeFinanciereReponse periode,
                                   long numerateur, long denominateur, BigDecimal valeur) {
}
