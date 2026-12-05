package ca.vinaitsolution.pci.patient.application.vue;

import java.time.LocalDate;
import java.util.UUID;

/** Ligne du résultat de recherche (UI-31). */
public record PatientResumeVue(UUID id, String nom, String prenom, LocalDate dateNaissance, String etatIdentite) {

    /** Le nom, la date de naissance et les identifiants ne paraissent dans aucune trace (ADR 0040, normes §3.4). */
    @Override
    public String toString() {
        return "PatientResumeVue[id=" + id + ", nom=***]";
    }
}
