package ca.vinaitsolution.pci.alerte.infrastructure;

import ca.vinaitsolution.pci.alerte.application.port.StatutPorteur;
import ca.vinaitsolution.pci.alerte.domaine.port.PortageRepository;
import ca.vinaitsolution.pci.alerte.doublure.StatutPorteurContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat du statut de porteur contre Spring Data JPA et PostgreSQL réel, sous RLS. */
class StatutPorteurAdaptateurTest extends IntegrationPostgres implements StatutPorteurContrat {

    @Autowired
    private PortageRepository portages;

    @Autowired
    private StatutPorteur statut;

    @Override
    public PortageRepository portages() {
        return portages;
    }

    @Override
    public StatutPorteur statut() {
        return statut;
    }
}
