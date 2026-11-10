package ca.vinaitsolution.pci.patient.api.dto;

import java.time.LocalDate;
import java.util.List;

/** Corps de {@code POST /api/v1/patients}. */
public record NouveauPatientDemande(String nom, String prenom, LocalDate dateNaissance,
                                    List<IdentifiantSaisiDemande> identifiants) {
}
