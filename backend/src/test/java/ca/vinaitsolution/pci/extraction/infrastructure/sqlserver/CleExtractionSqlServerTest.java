package ca.vinaitsolution.pci.extraction.infrastructure.sqlserver;

import ca.vinaitsolution.pci.extraction.application.port.ClesExtractionLecture;
import ca.vinaitsolution.pci.extraction.doublure.CleExtractionContrat;
import ca.vinaitsolution.pci.extraction.domaine.port.CleExtractionRepository;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat des clés d'extraction contre Spring Data JPA / Hibernate et SQL Server réel, sous politique de sécurité (ST-70 d). */
class CleExtractionSqlServerTest extends IntegrationSqlServer implements CleExtractionContrat {

    @Autowired
    private CleExtractionRepository depot;

    @Autowired
    private ClesExtractionLecture lecture;

    @Override
    public CleExtractionRepository depot() {
        return depot;
    }

    @Override
    public ClesExtractionLecture lecture() {
        return lecture;
    }
}
