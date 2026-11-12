package ca.vinaitsolution.pci.locataire.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.domaine.port.DestructionRepository;
import ca.vinaitsolution.pci.locataire.doublure.DestructionRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.support.Jetons;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

/** Contrat du registre des destructions contre Spring Data JPA et PostgreSQL (portée plateforme). */
class DestructionRepositoryAdaptateurTest extends IntegrationPostgres implements DestructionRepositoryContrat {

    @Autowired
    private DestructionRepository destructions;

    @Override
    public DestructionRepository destructions() {
        return destructions;
    }

    @Override
    public LocataireId tenantInscrit() {
        UUID locataire = UUID.randomUUID();
        Jetons.inscrire(locataire);
        return new LocataireId(locataire);
    }
}
