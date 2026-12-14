package ca.vinaitsolution.pci.locataire.infrastructure.sqlserver;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.domaine.port.DestructionRepository;
import ca.vinaitsolution.pci.locataire.domaine.port.LocataireRepository;
import ca.vinaitsolution.pci.locataire.doublure.DestructionRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat de la demande et de l'attestation de destruction (document JSON) exécuté sur SQL Server (ST-70 c). */
class DestructionSqlServerTest extends IntegrationSqlServer implements DestructionRepositoryContrat {

    @Autowired
    private DestructionRepository destructions;

    @Autowired
    private LocataireRepository registre;

    @Override
    public DestructionRepository destructions() {
        return destructions;
    }

    @Override
    public LocataireId tenantInscrit() {
        return InscriptionSqlServer.inscrire(registre);
    }
}
