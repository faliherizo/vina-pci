package ca.vinaitsolution.pci.evenement.infrastructure.sqlserver;

import ca.vinaitsolution.pci.evenement.application.port.MesureEvenements;
import ca.vinaitsolution.pci.evenement.domaine.port.EvenementRepository;
import ca.vinaitsolution.pci.evenement.doublure.MesureEvenementsContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat du rapport des événements (lecture HQL, valeurs JSON lues en Java) sur SQL Server (ST-70 d). */
class MesureEvenementsSqlServerTest extends IntegrationSqlServer implements MesureEvenementsContrat {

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
