package ca.vinaitsolution.pci.locataire.api.dto;

import java.util.UUID;

/** Tenant vu depuis un module (ST-65, CA-3) : statut du tenant ({@code ACTIF}, {@code SUSPENDU}), état du module chez lui. */
public record LocataireModuleReponse(UUID id, String code, String nom, String statut, boolean estModuleActif) {
}
