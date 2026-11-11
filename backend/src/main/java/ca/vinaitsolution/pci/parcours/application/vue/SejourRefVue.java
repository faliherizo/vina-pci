package ca.vinaitsolution.pci.parcours.application.vue;

import java.util.UUID;

/** Un séjour et son patient, en identifiants seulement. */
public record SejourRefVue(UUID id, UUID patientId) {
}
