package ca.vinaitsolution.pci.analytique.api.dto;

import java.time.LocalDate;

/** Paramètres d'une proposition de périodes (ST-16 b) : stratégie du code et premier jour de l'exercice. */
public record GenerationPeriodesDemande(String strategie, LocalDate debut) {
}
