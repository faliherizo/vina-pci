package ca.vinaitsolution.pci.evenement.infrastructure;

import ca.vinaitsolution.pci.evenement.application.port.MesureEvenements;
import ca.vinaitsolution.pci.evenement.domaine.port.EvenementRepository;
import ca.vinaitsolution.pci.evenement.doublure.MesureEvenementsContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat du rapport des événements contre l'adaptateur JdbcClient et PostgreSQL réel, sous RLS. */
class MesureEvenementsAdaptateurTest extends IntegrationPostgres implements MesureEvenementsContrat {

    @Autowired
    private EvenementRepository evenements;

    @Autowired
    private MesureEvenements mesure;

    @Override
    public EvenementRepository evenements() {
        return evenements;
    }

    @Override
    public MesureEvenements mesure() {
        return mesure;
    }
}
