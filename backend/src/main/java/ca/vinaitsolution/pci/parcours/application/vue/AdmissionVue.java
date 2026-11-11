package ca.vinaitsolution.pci.parcours.application.vue;

import java.time.LocalDateTime;

/** Admission transmise par un autre module (identifiants en UUID textuels) : patient, installation, visite, unité, moment. */
public record AdmissionVue(String patientId, String installationId, String numeroVisite, String uniteId,
                           LocalDateTime moment) {
}
