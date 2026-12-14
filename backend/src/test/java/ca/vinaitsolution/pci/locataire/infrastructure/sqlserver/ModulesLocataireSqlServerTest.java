package ca.vinaitsolution.pci.locataire.infrastructure.sqlserver;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.port.ModulesLocataireLecture;
import ca.vinaitsolution.pci.locataire.domaine.port.LocataireRepository;
import ca.vinaitsolution.pci.locataire.domaine.port.ModulesLocataireRepository;
import ca.vinaitsolution.pci.locataire.doublure.ModulesLocataireContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

/** Contrat de l'accès fonctionnel (modules désactivés en XML, offre) exécuté sur SQL Server (ST-70 c). */
class ModulesLocataireSqlServerTest extends IntegrationSqlServer implements ModulesLocataireContrat {

    @Autowired
    private ModulesLocataireRepository modules;

    @Autowired
    private ModulesLocataireLecture lecture;

    @Autowired
    private LocataireRepository registre;

    @Override
    public ModulesLocataireRepository modules() {
        return modules;
    }

    @Override
    public ModulesLocataireLecture lecture() {
        return lecture;
    }

    @Override
    public LocataireId tenantInscrit() {
        return InscriptionSqlServer.inscrire(registre);
    }
}
