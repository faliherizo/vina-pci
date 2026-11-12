package ca.vinaitsolution.pci.locataire.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.domaine.port.DestructionRepository;

import java.util.UUID;

/** Le contrat exécuté contre la doublure en mémoire. */
class DestructionMemoireTest implements DestructionRepositoryContrat {

    private final DestructionMemoire memoire = new DestructionMemoire();

    @Override
    public DestructionRepository destructions() {
        return memoire;
    }

    @Override
    public LocataireId tenantInscrit() {
        return new LocataireId(UUID.randomUUID());
    }
}
