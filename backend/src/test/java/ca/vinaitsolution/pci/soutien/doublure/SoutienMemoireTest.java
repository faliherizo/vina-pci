package ca.vinaitsolution.pci.soutien.doublure;

import ca.vinaitsolution.pci.soutien.application.port.BilletsDemandeurLecture;
import ca.vinaitsolution.pci.soutien.application.port.BilletsPlateforme;
import ca.vinaitsolution.pci.soutien.application.port.BilletsPlateformeLecture;
import ca.vinaitsolution.pci.soutien.application.port.CapturesLecture;
import ca.vinaitsolution.pci.soutien.application.port.CapturesPlateforme;
import ca.vinaitsolution.pci.soutien.domaine.port.BilletRepository;

/** Les contrats des ports du soutien exécutés contre la doublure en mémoire. */
class SoutienMemoireTest implements BilletRepositoryContrat, LecturesSoutienContrat {

    private final SoutienMemoire memoire = new SoutienMemoire();

    @Override
    public BilletRepository billets() {
        return memoire;
    }

    @Override
    public BilletsPlateforme plateforme() {
        return memoire;
    }

    @Override
    public CapturesLecture capturesDemandeur() {
        return memoire;
    }

    @Override
    public CapturesPlateforme capturesPlateforme() {
        return memoire;
    }

    @Override
    public BilletsDemandeurLecture lectureDemandeur() {
        return memoire;
    }

    @Override
    public BilletsPlateformeLecture lecturePlateforme() {
        return memoire;
    }
}
