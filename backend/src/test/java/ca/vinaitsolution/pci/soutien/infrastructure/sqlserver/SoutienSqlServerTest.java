package ca.vinaitsolution.pci.soutien.infrastructure.sqlserver;

import ca.vinaitsolution.pci.soutien.application.port.BilletsDemandeurLecture;
import ca.vinaitsolution.pci.soutien.application.port.BilletsPlateforme;
import ca.vinaitsolution.pci.soutien.application.port.BilletsPlateformeLecture;
import ca.vinaitsolution.pci.soutien.application.port.CapturesLecture;
import ca.vinaitsolution.pci.soutien.application.port.CapturesPlateforme;
import ca.vinaitsolution.pci.soutien.domaine.port.BilletRepository;
import ca.vinaitsolution.pci.soutien.doublure.BilletRepositoryContrat;
import ca.vinaitsolution.pci.soutien.doublure.LecturesSoutienContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;



/** Contrats d'écriture et de lecture du soutien sur SQL Server (ST-70 d) : portée du tenant et portée plateforme de l'éditeur. */
class SoutienSqlServerTest extends IntegrationSqlServer implements BilletRepositoryContrat, LecturesSoutienContrat {

    @Autowired
    private BilletRepository billets;

    @Autowired
    private BilletsPlateforme plateforme;

    @Autowired
    private CapturesLecture capturesDemandeur;

    @Autowired
    private CapturesPlateforme capturesPlateforme;

    @Autowired
    private BilletsDemandeurLecture lectureDemandeur;

    @Autowired
    private BilletsPlateformeLecture lecturePlateforme;

    @Override
    public BilletRepository billets() {
        return billets;
    }

    @Override
    public BilletsPlateforme plateforme() {
        return plateforme;
    }

    @Override
    public CapturesLecture capturesDemandeur() {
        return capturesDemandeur;
    }

    @Override
    public CapturesPlateforme capturesPlateforme() {
        return capturesPlateforme;
    }

    @Override
    public BilletsDemandeurLecture lectureDemandeur() {
        return lectureDemandeur;
    }

    @Override
    public BilletsPlateformeLecture lecturePlateforme() {
        return lecturePlateforme;
    }
}
