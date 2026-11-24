package ca.vinaitsolution.pci.parcours.infrastructure;

import ca.vinaitsolution.pci.parcours.application.port.MesureReadmissions;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.doublure.MesureReadmissionsContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des réadmissions contre l'adaptateur JdbcClient et PostgreSQL réel, sous RLS. */
class MesureReadmissionsAdaptateurTest extends IntegrationPostgres implements MesureReadmissionsContrat {

    @Autowired
    private SejourRepository sejours;

    @Autowired
    private MesureReadmissions mesure;

    @Override
    public SejourRepository sejours() {
        return sejours;
    }

    @Override
    public MesureReadmissions mesure() {
        return mesure;
    }
}
