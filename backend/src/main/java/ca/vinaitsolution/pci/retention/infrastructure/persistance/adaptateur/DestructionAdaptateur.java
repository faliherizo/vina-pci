package ca.vinaitsolution.pci.retention.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.retention.application.port.Destruction;
import ca.vinaitsolution.pci.retention.infrastructure.persistance.depot.RoutinesRetentionDepot;
import ca.vinaitsolution.pci.retention.infrastructure.persistance.depot.RoutinesRetentionDepot.Lot;
import ca.vinaitsolution.pci.retention.infrastructure.persistance.depot.RoutinesRetentionDepot.Routine;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/** Destruction par la seule routine {@code retention.purger} (ADR 0015) : le rôle applicatif n'a aucun DELETE. */
@Repository
public class DestructionAdaptateur implements Destruction {

    private final RoutinesRetentionDepot routines;
    private final PorteeLocataire portee;

    public DestructionAdaptateur(RoutinesRetentionDepot routines, PorteeLocataire portee) {
        this.routines = routines;
        this.portee = portee;
    }

    @Override
    @Transactional
    public int detruire(LocataireId locataire, String categorie, Instant avant, int limite) {
        portee.appliquer(locataire);
        return routines.executer(Routine.PURGER, new Lot(locataire, categorie, avant, limite));
    }
}
