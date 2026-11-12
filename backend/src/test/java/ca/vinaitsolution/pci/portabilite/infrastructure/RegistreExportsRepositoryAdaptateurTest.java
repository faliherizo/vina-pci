package ca.vinaitsolution.pci.portabilite.infrastructure;

import ca.vinaitsolution.pci.portabilite.application.port.ExportLecture;
import ca.vinaitsolution.pci.portabilite.domaine.port.RegistreExportsRepository;
import ca.vinaitsolution.pci.portabilite.doublure.RegistreExportsContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat du registre des exports contre Spring Data JPA et PostgreSQL (RLS forcée). */
class RegistreExportsRepositoryAdaptateurTest extends IntegrationPostgres implements RegistreExportsContrat {

    @Autowired
    private RegistreExportsRepository registre;

    @Autowired
    private ExportLecture lecture;

    @Override
    public RegistreExportsRepository registre() {
        return registre;
    }

    @Override
    public ExportLecture lecture() {
        return lecture;
    }
}
