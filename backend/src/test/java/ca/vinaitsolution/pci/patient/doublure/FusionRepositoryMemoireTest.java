package ca.vinaitsolution.pci.patient.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.domaine.port.FusionRepository;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;

import java.util.UUID;

class FusionRepositoryMemoireTest implements FusionRepositoryContrat {

    private final FusionRepositoryMemoire memoire = new FusionRepositoryMemoire();
    private final LocataireId locataire = new LocataireId(UUID.randomUUID());

    @Override
    public FusionRepository fusions() {
        return memoire;
    }

    @Override
    public LocataireId locataire() {
        return locataire;
    }

    @Override
    public PatientId patient() {
        return FusionsFabrique.patient();
    }
}
