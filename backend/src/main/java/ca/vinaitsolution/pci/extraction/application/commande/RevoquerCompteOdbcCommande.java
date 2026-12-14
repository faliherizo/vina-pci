package ca.vinaitsolution.pci.extraction.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.domaine.valeur.NomCompteOdbc;

/** Révocation d'un compte ODBC actif du tenant (ST-74) : le rôle de la base est supprimé. */
public record RevoquerCompteOdbcCommande(LocataireId locataire, NomCompteOdbc nom, Acteur auteur) {
}
