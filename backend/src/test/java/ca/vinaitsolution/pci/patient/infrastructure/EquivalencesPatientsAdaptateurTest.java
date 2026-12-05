package ca.vinaitsolution.pci.patient.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.port.EquivalencesPatients;
import ca.vinaitsolution.pci.patient.application.port.FusionsPatients;
import ca.vinaitsolution.pci.patient.domaine.entite.Patient;
import ca.vinaitsolution.pci.patient.domaine.port.PatientRepository;
import ca.vinaitsolution.pci.patient.doublure.EquivalencesPatientsContrat;
import ca.vinaitsolution.pci.patient.doublure.PatientsFabrique;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

/** Contrat du port publié EquivalencesPatients sur PostgreSQL réel : fusions appliquées par le port publié, RLS forcée. */
class EquivalencesPatientsAdaptateurTest extends IntegrationPostgres implements EquivalencesPatientsContrat {

    @Autowired
    private EquivalencesPatients equivalences;

    @Autowired
    private FusionsPatients fusions;

    @Autowired
    private PatientRepository patients;

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());

    @Override
    public EquivalencesPatients equivalences() {
        return equivalences;
    }

    @Override
    public LocataireId locataire() {
        return locataire;
    }

    @Override
    public String dossier() {
        Patient patient = PatientsFabrique.patient(locataire);
        patients.ajouter(patient);
        return patient.id().valeur().toString();
    }

    @Override
    public void fusionner(String survivant, String absorbe) {
        fusions.fusionner(locataire, survivant, absorbe, "ADT A40 ST-38 b");
    }
}
