package ca.vinaitsolution.pci.patient.application.vue;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Fiche patient (UI-32) : état civil et identifiants masqués. */
public record PatientVue(UUID id, String nom, String prenom, LocalDate dateNaissance, String etatIdentite,
                         List<IdentifiantMasqueVue> identifiants) {

    public PatientVue {
        identifiants = List.copyOf(identifiants);
    }
}
