package ca.vinaitsolution.pci.patient.api.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record PatientReponse(UUID id, String nom, String prenom, LocalDate dateNaissance, String etatIdentite,
                             List<IdentifiantMasqueReponse> identifiants, UUID sexeId) {

    /** Le nom, la date de naissance et les identifiants ne paraissent dans aucune trace (ADR 0040, normes §3.4). */
    @Override
    public String toString() {
        return "PatientReponse[id=" + id + ", nom=***]";
    }
}
