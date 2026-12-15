package ca.vinaitsolution.pci.precaution.infrastructure.sqlserver;

import ca.vinaitsolution.pci.precaution.application.port.StatutPrecautions;
import ca.vinaitsolution.pci.precaution.domaine.port.PrecautionRepository;
import ca.vinaitsolution.pci.precaution.doublure.StatutPrecautionsContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** {@link StatutPrecautionsContrat} sur SQL Server (ST-70 d) : précaution en vigueur pendant une journée. */
class StatutPrecautionsSqlServerTest extends IntegrationSqlServer implements StatutPrecautionsContrat {

    @Autowired
    private PrecautionRepository precautions;

    @Autowired
    private StatutPrecautions statut;

    @Override
    public PrecautionRepository precautions() {
        return precautions;
    }

    @Override
    public StatutPrecautions statut() {
        return statut;
    }
}
