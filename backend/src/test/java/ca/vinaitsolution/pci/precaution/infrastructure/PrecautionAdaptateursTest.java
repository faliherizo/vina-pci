package ca.vinaitsolution.pci.precaution.infrastructure;

import ca.vinaitsolution.pci.commun.infrastructure.persistance.RejeuInterblocage;
import ca.vinaitsolution.pci.precaution.application.port.PrecautionLecture;
import ca.vinaitsolution.pci.precaution.domaine.port.ParametresPrecautionRepository;
import ca.vinaitsolution.pci.precaution.domaine.port.PrecautionRepository;
import ca.vinaitsolution.pci.precaution.doublure.PrecautionRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des précautions contre Spring Data JPA / Hibernate et PostgreSQL réel (ADR 0009). */
class PrecautionAdaptateursTest extends IntegrationPostgres implements PrecautionRepositoryContrat, LeveesConcurrentesContrat {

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
