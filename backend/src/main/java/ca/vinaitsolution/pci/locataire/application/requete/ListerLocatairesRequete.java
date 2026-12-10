package ca.vinaitsolution.pci.locataire.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.locataire.application.critere.CriteresRegistre;

public record ListerLocatairesRequete(Pagination pagination, CriteresRegistre criteres) {
}
