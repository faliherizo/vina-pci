package ca.vinaitsolution.pci.parcours.infrastructure.persistance.enregistrement;

import java.time.LocalDateTime;
import java.util.UUID;

/** Séjour index et sa première réadmission, lus en projection HQL (ST-18). */
public record ReadmissionEnregistrement(UUID sejourIndex, String visiteIndex, LocalDateTime sortiLe, UUID patientId,
                                        UUID sejourReadmission, UUID installationReadmission, LocalDateTime readmisLe) {
}
