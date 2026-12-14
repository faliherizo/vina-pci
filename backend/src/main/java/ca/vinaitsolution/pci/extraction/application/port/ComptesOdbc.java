package ca.vinaitsolution.pci.extraction.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.MotDePasseOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.NomCompteOdbc;

/**
 * Comptes ODBC du tenant dans la base (ST-74, ADR 0064) : un compte ne lit que le schéma de rapports dé-identifié de son tenant. Le
 * mot de passe ne quitte pas l'adaptateur autrement que sous forme de vérificateur.
 */
public interface ComptesOdbc {

    void creer(LocataireId locataire, CompteOdbc compte, MotDePasseOdbc motDePasse);

    void renouveler(LocataireId locataire, NomCompteOdbc nom, MotDePasseOdbc motDePasse);

    void revoquer(LocataireId locataire, NomCompteOdbc nom);
}
