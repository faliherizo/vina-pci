package ca.vinaitsolution.pci.retention.doublure;

import ca.vinaitsolution.pci.retention.domaine.port.DureesRetentionRepository;

/** Le contrat exécuté contre la doublure en mémoire. */
class DureesRetentionMemoireTest implements DureesRetentionRepositoryContrat {

    private final DureesRetentionMemoire memoire = new DureesRetentionMemoire();

    @Override
    public DureesRetentionRepository politiques() {
        return memoire;
    }
}
