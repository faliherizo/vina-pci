package ca.vinaitsolution.pci.audit.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Optional;

/** Versions d'un objet : famille et objet requis (400 par champ). */
public record LireVersionsRequete(LocataireId locataire, Optional<String> famille, Optional<String> objet, Pagination pagination) {
}
