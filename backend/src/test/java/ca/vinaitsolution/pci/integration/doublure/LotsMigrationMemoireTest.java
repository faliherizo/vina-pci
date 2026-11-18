package ca.vinaitsolution.pci.integration.doublure;

import ca.vinaitsolution.pci.integration.application.port.LotMigrationLecture;
import ca.vinaitsolution.pci.integration.domaine.port.LotMigrationRepository;

/** Contrat des rapports de lots de migration contre la doublure. */
class LotsMigrationMemoireTest implements LotMigrationContrat {

    private final LotsMigrationMemoire memoire = new LotsMigrationMemoire();

    @Override
    public LotMigrationRepository lots() {
        return memoire;
    }

    @Override
    public LotMigrationLecture lecture() {
        return memoire;
    }
}
