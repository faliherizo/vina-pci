package ca.vinaitsolution.pci.integration.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.UUID;

/** Lignes rejetées d'une reprise du tenant (ST-47). */
public record ListerRejetsRepriseRequete(LocataireId locataire, UUID reprise, Pagination pagination) {
}
