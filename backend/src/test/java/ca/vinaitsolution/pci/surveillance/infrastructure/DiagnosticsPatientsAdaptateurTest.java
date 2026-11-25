package ca.vinaitsolution.pci.surveillance.infrastructure;

import ca.vinaitsolution.pci.support.IntegrationPostgres;
import ca.vinaitsolution.pci.surveillance.application.port.DiagnosticsPatients;
import ca.vinaitsolution.pci.surveillance.domaine.port.CasRepository;
import ca.vinaitsolution.pci.surveillance.doublure.DiagnosticsPatientsContrat;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des cas des patients contre l'adaptateur JdbcClient et PostgreSQL réel, sous RLS. */
class DiagnosticsPatientsAdaptateurTest extends IntegrationPostgres implements DiagnosticsPatientsContrat {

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
