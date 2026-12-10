package ca.vinaitsolution.pci.locataire.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;

public record ListerLocatairesDuModuleRequete(String module, Pagination pagination) {
}
