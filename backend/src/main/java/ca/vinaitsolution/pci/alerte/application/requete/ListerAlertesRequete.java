package ca.vinaitsolution.pci.alerte.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** {@code estEnAttente} : la file (non accusées) ; sinon l'historique complet. */
public record ListerAlertesRequete(LocataireId locataire, boolean estEnAttente, Pagination pagination) {
}
