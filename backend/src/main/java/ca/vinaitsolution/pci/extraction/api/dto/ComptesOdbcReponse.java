package ca.vinaitsolution.pci.extraction.api.dto;

import java.util.List;

/**
 * Comptes ODBC actifs du tenant, point d'accès et plafond (ST-74) ; liste bornée par le plafond, donc non paginée. {@code modesOfferts} :
 * modes que l'installation permet de créer, dans l'ordre MOT_DE_PASSE puis ENTRA (ST-77).
 */
public record ComptesOdbcReponse(List<CompteOdbcReponse> comptes, PointAccesOdbcReponse pointAcces, int plafond, List<String> modesOfferts) {
}
