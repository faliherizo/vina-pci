package ca.vinaitsolution.pci.patient.api.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Corps de {@code POST /api/v1/patients}. */
public record NouveauPatientDemande(String nom, String prenom, LocalDate dateNaissance,
                                    List<IdentifiantSaisiDemande> identifiants, UUID sexeId) {

    /** Le nom, la date de naissance et les identifiants ne paraissent dans aucune trace (ADR 0040, normes §3.4). */
    @Override
    public String toString() {
        return "NouveauPatientDemande[***]";
    }
}
