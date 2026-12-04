package ca.vinaitsolution.pci.parcours.application.vue;

import java.util.UUID;

/** Patients-jours passés dans une unité de soins sur une période (ST-36 b ; conventions de ST-03 bis, présence par présence). */
public record PresenceUniteVue(UUID uniteId, long patientsJours) {
}
