package ca.vinaitsolution.pci.exposition.application.vue;

import java.time.LocalDate;
import java.util.UUID;

/** Cas à attribuer à une intervention (ST-21) : identifiant, patient, installation, jour de début. */
public record CasAttribuableVue(UUID id, UUID patientId, UUID installationId, LocalDate debut) {
}
