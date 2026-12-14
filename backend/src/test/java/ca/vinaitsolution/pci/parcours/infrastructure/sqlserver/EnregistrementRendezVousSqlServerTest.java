package ca.vinaitsolution.pci.parcours.infrastructure.sqlserver;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.port.EnregistrementRendezVous;
import ca.vinaitsolution.pci.parcours.doublure.EnregistrementRendezVousContrat;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

/** Contrat du port publié {@link EnregistrementRendezVous} sur SQL Server (ST-70 d). */
class EnregistrementRendezVousSqlServerTest extends IntegrationSqlServer implements EnregistrementRendezVousContrat {

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final LocataireId voisin = new LocataireId(UUID.randomUUID());

    @Autowired
    private EnregistrementRendezVous enregistrement;

    @Override
    public EnregistrementRendezVous enregistrement() {
        return enregistrement;
    }

    @Override
    public LocataireId locataire() {
        return locataire;
    }

    @Override
    public LocataireId voisin() {
        return voisin;
    }
}
