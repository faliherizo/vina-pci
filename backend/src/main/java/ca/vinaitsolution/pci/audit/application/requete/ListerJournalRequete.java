package ca.vinaitsolution.pci.audit.application.requete;

import ca.vinaitsolution.pci.audit.application.critere.CriteresJournal;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public record ListerJournalRequete(LocataireId locataire, CriteresJournal criteres, Pagination pagination) {
}
