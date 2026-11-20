package ca.vinaitsolution.pci.analytique.api.dto;

import java.time.LocalDate;
import java.util.List;

/** Enregistrement d'un exercice financier (ST-16 b) : nom et périodes dans l'ordre (bornes incluses). */
public record ExerciceDemande(String nom, List<Periode> periodes) {

    /** Bornes saisies d'une période. */
    public record Periode(LocalDate debut, LocalDate fin) {
    }
}
