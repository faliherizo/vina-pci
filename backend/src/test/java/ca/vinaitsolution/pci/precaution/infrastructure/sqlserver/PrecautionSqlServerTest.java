package ca.vinaitsolution.pci.precaution.infrastructure.sqlserver;

import ca.vinaitsolution.pci.commun.infrastructure.persistance.RejeuInterblocage;
import ca.vinaitsolution.pci.precaution.application.port.PrecautionLecture;
import ca.vinaitsolution.pci.precaution.domaine.port.ParametresPrecautionRepository;
import ca.vinaitsolution.pci.precaution.domaine.port.PrecautionRepository;
import ca.vinaitsolution.pci.precaution.doublure.PrecautionRepositoryContrat;
import ca.vinaitsolution.pci.precaution.infrastructure.LeveesConcurrentesContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** {@link PrecautionRepositoryContrat} sur SQL Server (ST-70 d) : précautions, levées et paramètres du tenant. */
class PrecautionSqlServerTest extends IntegrationSqlServer implements PrecautionRepositoryContrat, LeveesConcurrentesContrat {

    @Autowired
    private PrecautionRepository precautions;

    @Autowired
    private RejeuInterblocage rejeu;

    @Autowired
    private ParametresPrecautionRepository parametres;

    @Autowired
    private PrecautionLecture lecture;

    @Override
    public PrecautionRepository precautions() {
        return precautions;
    }

    @Override
    public ParametresPrecautionRepository parametres() {
        return parametres;
    }

    @Override
    public PrecautionLecture lecture() {
        return lecture;
    }

    @Override
    public RejeuInterblocage rejeu() {
        return rejeu;
    }
}
