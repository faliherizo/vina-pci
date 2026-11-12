package ca.vinaitsolution.pci.eclosion.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** {@code estOuverte} : les éclosions ouvertes seulement ; sinon tout le registre. */
public record ListerEclosionsRequete(LocataireId locataire, boolean estOuverte, Pagination pagination) {
}
