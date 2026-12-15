package ca.vinaitsolution.pci.surveillance.infrastructure.sqlserver;

import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import ca.vinaitsolution.pci.surveillance.application.port.DiagnosticsPatients;
import ca.vinaitsolution.pci.surveillance.domaine.port.CasRepository;
import ca.vinaitsolution.pci.surveillance.doublure.DiagnosticsPatientsContrat;
import org.springframework.beans.factory.annotation.Autowired;

/** {@link DiagnosticsPatientsContrat} sur SQL Server (ST-70 d) : JPQL par lots de patients, ordre du port. */
class DiagnosticsPatientsSqlServerTest extends IntegrationSqlServer implements DiagnosticsPatientsContrat {

    @Autowired
    private CasRepository cas;

    @Autowired
    private DiagnosticsPatients diagnostics;

    @Override
    public CasRepository cas() {
        return cas;
    }

    @Override
    public DiagnosticsPatients diagnostics() {
        return diagnostics;
    }
}
