package ca.vinaitsolution.pci.exposition.application.vue;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Dénominateurs d'une installation sur une période (règle 4, CA-3). */
public record DenominateursVue(UUID installationId, LocalDate debut, LocalDate fin, long patientsJours, List<Valeur> valeurs) {

    public DenominateursVue {
        valeurs = List.copyOf(valeurs);
    }

    public record Valeur(UUID typeId, String mode, long valeur) {
    }
}
