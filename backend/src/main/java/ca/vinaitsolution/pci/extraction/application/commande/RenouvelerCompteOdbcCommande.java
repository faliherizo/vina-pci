package ca.vinaitsolution.pci.extraction.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.domaine.valeur.NomCompteOdbc;

/** Rotation du mot de passe d'un compte ODBC actif du tenant (ST-74). */
public record RenouvelerCompteOdbcCommande(LocataireId locataire, NomCompteOdbc nom, Acteur auteur) {
}
