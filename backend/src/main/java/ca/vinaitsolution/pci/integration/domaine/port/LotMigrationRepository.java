package ca.vinaitsolution.pci.integration.domaine.port;

import ca.vinaitsolution.pci.integration.domaine.entite.LotMigration;

/** Rapports des lots de migration du tenant (ST-10). */
public interface LotMigrationRepository {

    void ajouter(LotMigration lot);
}
