package ca.vinaitsolution.pci.locataire.application.vue;

import java.util.UUID;

/** Tenant vu depuis un module (ST-65, CA-3) : statut du tenant et état du module chez lui. */
public record LocataireModuleVue(UUID id, String code, String nom, boolean estActif, boolean estModuleActif) {
}
