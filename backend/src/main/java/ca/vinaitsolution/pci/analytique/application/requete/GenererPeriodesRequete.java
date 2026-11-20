package ca.vinaitsolution.pci.analytique.application.requete;

import java.time.LocalDate;
import java.util.Optional;

/** Proposition de périodes pour un exercice commençant à {@code debut}, selon une stratégie du code (ST-16 b, H-6). */
public record GenererPeriodesRequete(Optional<String> strategie, Optional<LocalDate> debut) {
}
