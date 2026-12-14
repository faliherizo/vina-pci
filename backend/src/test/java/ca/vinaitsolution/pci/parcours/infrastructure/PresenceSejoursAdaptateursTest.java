package ca.vinaitsolution.pci.parcours.infrastructure;

import ca.vinaitsolution.pci.parcours.application.port.PresenceSejours;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.doublure.PresenceSejoursContrat;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.springframework.beans.factory.annotation.Autowired;

/** {@link PresenceSejoursContrat} sur PostgreSQL réel : agrégat HQL des patients-jours, sous la portée du tenant. */
class PresenceSejoursAdaptateursTest extends IntegrationPostgres implements PresenceSejoursContrat {

    @Autowired
    private SejourRepository sejours;

    @Autowired
    private PresenceSejours presence;

    @Override
    public SejourRepository sejours() {
        return sejours;
    }

    @Override
    public PresenceSejours presence() {
        return presence;
    }
}
