package ca.vinaitsolution.pci.patient.infrastructure.sqlserver;

import ca.vinaitsolution.pci.patient.application.port.ChiffrementIdentifiants;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementNoms;
import ca.vinaitsolution.pci.patient.application.port.DonneesDeclarationPatient;
import ca.vinaitsolution.pci.patient.application.port.IdentifiantProtegeLecture;
import ca.vinaitsolution.pci.patient.application.port.IdentifiantsEnClair;
import ca.vinaitsolution.pci.patient.application.port.IdentitesPatients;
import ca.vinaitsolution.pci.patient.application.port.PatientLecture;
import ca.vinaitsolution.pci.patient.domaine.port.FusionRepository;
import ca.vinaitsolution.pci.patient.domaine.port.PatientRepository;
import ca.vinaitsolution.pci.patient.doublure.LecturesPatientsContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** {@link LecturesPatientsContrat} sur SQL Server (ST-70 d), avec les adaptateurs Spring Data JPA du module. */
class LecturesPatientsSqlServerTest extends IntegrationSqlServer implements LecturesPatientsContrat {

    @Autowired
    private PatientRepository patients;

    @Autowired
    private FusionRepository fusions;

    @Autowired
    private ChiffrementNoms noms;

    @Autowired
    private ChiffrementIdentifiants identifiants;

    @Autowired
    private PatientLecture lecture;

    @Autowired
    private IdentifiantProtegeLecture proteges;

    @Autowired
    private IdentitesPatients identites;

    @Autowired
    private IdentifiantsEnClair enClair;

    @Autowired
    private DonneesDeclarationPatient declarations;

    @Override
    public Ports ports() {
        return new Ports(patients, fusions, new Chiffrements(noms, identifiants),
                new Lectures(lecture, proteges, identites, enClair, declarations));
    }
}
