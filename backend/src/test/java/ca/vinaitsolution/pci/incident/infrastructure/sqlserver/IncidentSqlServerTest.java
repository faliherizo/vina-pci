package ca.vinaitsolution.pci.incident.infrastructure.sqlserver;

import ca.vinaitsolution.pci.incident.application.port.EvenementSecuriteLecture;
import ca.vinaitsolution.pci.incident.domaine.port.EvenementSecuriteRepository;
import ca.vinaitsolution.pci.incident.domaine.port.SeuilsDetectionRepository;
import ca.vinaitsolution.pci.incident.doublure.IncidentRegistresContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des registres d'incident (événements de sécurité, seuils de détection) sur SQL Server (ST-70 d). */
class IncidentSqlServerTest extends IntegrationSqlServer implements IncidentRegistresContrat {

    @Autowired
    private EvenementSecuriteRepository evenements;

    @Autowired
    private EvenementSecuriteLecture lecture;

    @Autowired
    private SeuilsDetectionRepository seuils;

    @Override
    public EvenementSecuriteRepository evenements() {
        return evenements;
    }

    @Override
    public EvenementSecuriteLecture lecture() {
        return lecture;
    }

    @Override
    public SeuilsDetectionRepository seuils() {
        return seuils;
    }
}
