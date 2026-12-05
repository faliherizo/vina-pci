package ca.vinaitsolution.pci.patient.api.dto;

import java.time.LocalDate;
import java.util.UUID;

public record PatientResumeReponse(UUID id, String nom, String prenom, LocalDate dateNaissance, String etatIdentite) {

    /** Le nom, la date de naissance et les identifiants ne paraissent dans aucune trace (ADR 0040, normes §3.4). */
    @Override
    public String toString() {
        return "PatientResumeReponse[id=" + id + ", nom=***]";
    }
}
