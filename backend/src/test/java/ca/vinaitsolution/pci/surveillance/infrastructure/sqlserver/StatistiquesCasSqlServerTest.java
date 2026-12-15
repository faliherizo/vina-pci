package ca.vinaitsolution.pci.surveillance.infrastructure.sqlserver;

import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import ca.vinaitsolution.pci.surveillance.application.port.StatistiquesCas;
import ca.vinaitsolution.pci.surveillance.domaine.port.CasRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.DefinitionRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.surveillance.doublure.StatistiquesCasContrat;
import org.springframework.beans.factory.annotation.Autowired;

/** {@link StatistiquesCasContrat} sur SQL Server (ST-70 d) : agrégats HQL, ordre des identifiants identique à PostgreSQL. */
class StatistiquesCasSqlServerTest extends IntegrationSqlServer implements StatistiquesCasContrat {

    @Autowired
    private CasRepository cas;

    @Autowired
    private ParametresSurveillanceRepository parametres;

    @Autowired
    private StatistiquesCas statistiques;

    @Autowired
    private DefinitionRepository definitions;

    @Override
    public CasRepository cas() {
        return cas;
    }

    @Override
    public ParametresSurveillanceRepository parametres() {
        return parametres;
    }

    @Override
    public StatistiquesCas statistiques() {
        return statistiques;
    }

    @Override
    public DefinitionRepository definitions() {
        return definitions;
    }
}
