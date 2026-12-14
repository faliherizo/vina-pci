package ca.vinaitsolution.pci.extraction.api.dto;

import java.util.List;

/** Comptes ODBC actifs du tenant, point d'accès et plafond (ST-74) ; liste bornée par le plafond, donc non paginée. */
public record ComptesOdbcReponse(List<CompteOdbcReponse> comptes, PointAccesOdbcReponse pointAcces, int plafond) {
}
