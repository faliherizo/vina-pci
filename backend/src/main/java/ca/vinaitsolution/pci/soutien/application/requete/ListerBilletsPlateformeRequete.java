package ca.vinaitsolution.pci.soutien.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.soutien.application.critere.CriteresBillets;

public record ListerBilletsPlateformeRequete(CriteresBillets criteres, Pagination pagination) {
}
