package ca.vinaitsolution.pci.audit.application.requete;

import ca.vinaitsolution.pci.audit.application.critere.CriteresConsultations;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public record ListerConsultationsRequete(LocataireId locataire, CriteresConsultations criteres, Pagination pagination) {
}
