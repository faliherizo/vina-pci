package ca.vinaitsolution.pci.evenement.infrastructure.sqlserver;

import ca.vinaitsolution.pci.evenement.domaine.port.AlertesComplicationRepository;
import ca.vinaitsolution.pci.evenement.doublure.AlertesComplicationContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat de la désignation des formulaires déclencheurs sur SQL Server, sous la politique d'isolation (ST-70 d). */
class AlertesComplicationSqlServerTest extends IntegrationSqlServer implements AlertesComplicationContrat {

    @Autowired
    private AlertesComplicationRepository alertes;

    @Override
    public AlertesComplicationRepository alertes() {
        return alertes;
    }
}
