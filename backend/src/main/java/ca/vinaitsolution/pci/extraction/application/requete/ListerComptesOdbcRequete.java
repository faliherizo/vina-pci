package ca.vinaitsolution.pci.extraction.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** Comptes ODBC actifs du tenant (ST-74). */
public record ListerComptesOdbcRequete(LocataireId locataire) {
}
