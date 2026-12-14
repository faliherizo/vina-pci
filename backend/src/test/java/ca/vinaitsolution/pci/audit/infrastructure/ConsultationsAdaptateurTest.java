package ca.vinaitsolution.pci.audit.infrastructure;

import ca.vinaitsolution.pci.audit.application.port.ActiviteConsultations;
import ca.vinaitsolution.pci.audit.application.port.ConsultationLecture;
import ca.vinaitsolution.pci.audit.domaine.port.ConsultationSensibleRepository;
import ca.vinaitsolution.pci.audit.doublure.ConsultationsContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat du journal des consultations sensibles contre PostgreSQL réel, rôle applicatif soumis à la RLS (ST-70 c). */
class ConsultationsAdaptateurTest extends IntegrationPostgres implements ConsultationsContrat {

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
