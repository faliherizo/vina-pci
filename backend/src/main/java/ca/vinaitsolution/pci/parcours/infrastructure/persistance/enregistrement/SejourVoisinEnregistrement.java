package ca.vinaitsolution.pci.parcours.infrastructure.persistance.enregistrement;

import java.util.UUID;

/** Séjour d'un autre patient passé par une unité du patient index (ST-17), lu en projection JPQL. */
public record SejourVoisinEnregistrement(UUID id, UUID patientId, UUID installationId) {
}
