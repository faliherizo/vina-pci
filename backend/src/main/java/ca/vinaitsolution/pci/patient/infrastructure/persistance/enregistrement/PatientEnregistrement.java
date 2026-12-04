package ca.vinaitsolution.pci.patient.infrastructure.persistance.enregistrement;

import java.time.LocalDate;
import java.util.UUID;

/** Forme persistée d'une ligne de {@code patient.patient} : nom et prénom chiffrés, empreinte du nom (ADR 0040). */
public record PatientEnregistrement(UUID locataireId, UUID id, byte[] nomChiffre, byte[] prenomChiffre, byte[] empreinteNom,
                                    LocalDate dateNaissance, String etatIdentite, UUID sexeId) {
}
