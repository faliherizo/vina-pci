package ca.vinaitsolution.pci.extraction.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.application.port.IdentitesEntraOdbc;
import ca.vinaitsolution.pci.extraction.domaine.exception.ModeCompteOdbcNonOffert;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CompteOdbc;

/**
 * Moteur sans Entra ID (PostgreSQL, ST-77, CA-4) : le rattachement est toujours refusé par un code stable. La configuration refuse déjà
 * d'offrir ENTRA sur ce moteur ; ce refus garde le port total si l'offre venait à être contournée.
 */
public class IdentitesEntraIndisponiblesAdaptateur implements IdentitesEntraOdbc {

    @Override
    public void rattacher(LocataireId locataire, CompteOdbc compte) {
        throw new ModeCompteOdbcNonOffert();
    }
}
