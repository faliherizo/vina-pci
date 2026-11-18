package ca.vinaitsolution.pci.integration.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.integration.application.port.LotMigrationLecture;
import ca.vinaitsolution.pci.integration.application.requete.ListerLotsMigrationRequete;
import ca.vinaitsolution.pci.integration.application.vue.LotMigrationVue;

/** Rapports des lots de migration, paginés (ST-10). */
public class ListerLotsMigrationGestionnaire {

    private final LotMigrationLecture lecture;

    public ListerLotsMigrationGestionnaire(LotMigrationLecture lecture) {
        this.lecture = lecture;
    }

    public Page<LotMigrationVue> traiter(ListerLotsMigrationRequete requete) {
        return lecture.lots(requete.locataire(), requete.pagination());
    }
}
