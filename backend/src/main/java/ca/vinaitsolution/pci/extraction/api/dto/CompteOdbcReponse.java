package ca.vinaitsolution.pci.extraction.api.dto;

import java.time.Instant;

/**
 * Compte ODBC actif du tenant (ST-74) ; {@code renouveleLe} est absent tant que le mot de passe n'a pas été renouvelé ; {@code mode} :
 * MOT_DE_PASSE ou ENTRA (ST-77).
 */
public record CompteOdbcReponse(String nom, String libelle, String creePar, Instant creeLe, Instant renouveleLe, String mode) {
}
