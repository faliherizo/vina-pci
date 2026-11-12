package ca.vinaitsolution.pci.analytique.infrastructure;

import ca.vinaitsolution.pci.analytique.domaine.port.IndicateurRepository;
import ca.vinaitsolution.pci.analytique.doublure.IndicateurRepositoryContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat du dépôt des indicateurs contre Spring Data JPA et PostgreSQL réel (ADR 0009) : unicité du code garantie par la base. */
class IndicateurRepositoryAdaptateurTest extends IntegrationPostgres implements IndicateurRepositoryContrat {

    @Autowired
    private IndicateurRepository indicateurs;

    @Override
    public IndicateurRepository indicateurs() {
        return indicateurs;
    }
}
