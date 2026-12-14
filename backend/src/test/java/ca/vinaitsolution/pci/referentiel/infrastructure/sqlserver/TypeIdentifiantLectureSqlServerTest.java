package ca.vinaitsolution.pci.referentiel.infrastructure.sqlserver;

import ca.vinaitsolution.pci.referentiel.application.port.TypeIdentifiantLecture;
import ca.vinaitsolution.pci.referentiel.domaine.port.TypeIdentifiantRepository;
import ca.vinaitsolution.pci.referentiel.doublure.TypeIdentifiantLectureContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat de lecture des types d'identifiant exécuté sur SQL Server (ST-70 c). */
class TypeIdentifiantLectureSqlServerTest extends IntegrationSqlServer implements TypeIdentifiantLectureContrat {

    @Autowired
    private TypeIdentifiantLecture lecture;

    @Autowired
    private TypeIdentifiantRepository repository;

    @Override
    public TypeIdentifiantLecture lecture() {
        return lecture;
    }

    @Override
    public TypeIdentifiantRepository repository() {
        return repository;
    }
}
