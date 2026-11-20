package ca.vinaitsolution.pci.analytique.application.requete;

import java.util.Optional;
import java.util.UUID;

/** Taux ventilé (ST-16 b) : indicateur, installation et période du calcul, axe, exercice (axe période financière). */
public record CalculerIndicateurVentileRequete(CalculerIndicateurRequete calcul, Optional<String> axe, Optional<UUID> exercice) {
}
