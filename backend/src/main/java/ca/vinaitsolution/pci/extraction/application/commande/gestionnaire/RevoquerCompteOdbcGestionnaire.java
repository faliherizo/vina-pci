package ca.vinaitsolution.pci.extraction.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.extraction.application.commande.RevoquerCompteOdbcCommande;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbc;
import ca.vinaitsolution.pci.extraction.application.port.ComptesOdbcLecture;
import ca.vinaitsolution.pci.extraction.domaine.exception.CompteOdbcIntrouvable;

/** Révoque un compte ODBC actif du tenant (ST-74) : la connexion est aussitôt refusée. Journalisé (MT-05). */
public class RevoquerCompteOdbcGestionnaire {

    private final ComptesOdbc comptes;
    private final ComptesOdbcLecture lecture;

    public RevoquerCompteOdbcGestionnaire(ComptesOdbc comptes, ComptesOdbcLecture lecture) {
        this.comptes = comptes;
        this.lecture = lecture;
    }

    @ModificationConfiguration(domaine = "extraction.compte-odbc.revoquer", objet = "nom")
    public void traiter(RevoquerCompteOdbcCommande commande) {
        if (lecture.actif(commande.locataire(), commande.nom()).isEmpty()) {
            throw new CompteOdbcIntrouvable();
        }
        comptes.revoquer(commande.locataire(), commande.nom());
    }
}
