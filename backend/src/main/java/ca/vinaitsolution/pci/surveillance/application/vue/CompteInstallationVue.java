package ca.vinaitsolution.pci.surveillance.application.vue;

import java.util.UUID;

/** Nombre de cas d'une installation (ventilation, ST-08, EF-007). */
public record CompteInstallationVue(UUID installationId, long cas) {
}
