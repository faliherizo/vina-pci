package ca.vinaitsolution.pci.patient.application.vue;

import ca.vinaitsolution.pci.patient.domaine.valeur.NomPatient;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;

import java.util.Objects;

/** Patient dont le nom est encore en clair (écrit avant l'ADR 0040), à chiffrer par la migration planifiée. */
public record NomEnClairVue(PatientId patient, NomPatient nom) {

    public NomEnClairVue {
        Objects.requireNonNull(patient, "patient");
        Objects.requireNonNull(nom, "nom");
    }

    /** Le nom est un renseignement personnel : jamais dans une trace (normes §3.4). */
    @Override
    public String toString() {
        return "NomEnClairVue[patient=" + patient + ", nom=***]";
    }
}
