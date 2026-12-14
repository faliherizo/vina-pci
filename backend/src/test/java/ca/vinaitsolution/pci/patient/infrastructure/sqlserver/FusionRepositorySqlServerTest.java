package ca.vinaitsolution.pci.patient.infrastructure.sqlserver;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.domaine.entite.Patient;
import ca.vinaitsolution.pci.patient.domaine.port.FusionRepository;
import ca.vinaitsolution.pci.patient.domaine.port.PatientRepository;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import ca.vinaitsolution.pci.patient.doublure.FusionRepositoryContrat;
import ca.vinaitsolution.pci.patient.doublure.PatientsFabrique;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

/** Contrat du port FusionRepository sur SQL Server (ST-70 d), dossiers réels du tenant. */
class FusionRepositorySqlServerTest extends IntegrationSqlServer implements FusionRepositoryContrat {

    @Autowired
    private FusionRepository fusions;

    @Autowired
    private PatientRepository patients;

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());

    @Override
    public FusionRepository fusions() {
        return fusions;
    }

    @Override
    public LocataireId locataire() {
        return locataire;
    }

    /** Un patient réel du tenant : les fusions référencent des dossiers existants. */
    @Override
    public PatientId patient() {
        Patient patient = PatientsFabrique.patient(locataire);
        patients.ajouter(patient);
        return patient.id();
    }
}
