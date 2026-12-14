package ca.vinaitsolution.pci.audit.infrastructure.sqlserver;

import ca.vinaitsolution.pci.audit.application.port.ActiviteConsultations;
import ca.vinaitsolution.pci.audit.application.port.ConsultationLecture;
import ca.vinaitsolution.pci.audit.domaine.port.ConsultationSensibleRepository;
import ca.vinaitsolution.pci.audit.doublure.ConsultationsContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat du journal des consultations sensibles contre SQL Server (ST-70 c). */
class ConsultationsSqlServerTest extends IntegrationSqlServer implements ConsultationsContrat {

    @Autowired
    private ConsultationSensibleRepository journal;

    @Autowired
    private ConsultationLecture lecture;

    @Autowired
    private ActiviteConsultations activites;

    @Override
    public ConsultationSensibleRepository journal() {
        return journal;
    }

    @Override
    public ConsultationLecture lecture() {
        return lecture;
    }

    @Override
    public ActiviteConsultations activites() {
        return activites;
    }
}
