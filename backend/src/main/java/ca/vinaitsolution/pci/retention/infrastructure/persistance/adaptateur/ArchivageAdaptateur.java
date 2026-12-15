package ca.vinaitsolution.pci.retention.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.retention.application.port.Archivage;
import ca.vinaitsolution.pci.retention.infrastructure.persistance.depot.RoutinesRetentionDepot;
import ca.vinaitsolution.pci.retention.infrastructure.persistance.depot.RoutinesRetentionDepot.Lot;
import ca.vinaitsolution.pci.retention.infrastructure.persistance.depot.RoutinesRetentionDepot.Routine;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/** Archivage et disposition par les seules routines {@code retention.archiver} et {@code retention.disposer} (ADR 0031). */
@Repository
public class ArchivageAdaptateur implements Archivage {

    private final RoutinesRetentionDepot routines;
    private final PorteeLocataire portee;

    public ArchivageAdaptateur(RoutinesRetentionDepot routines, PorteeLocataire portee) {
        this.routines = routines;
        this.portee = portee;
    }

    @Override
    @Transactional
    public int archiver(LocataireId locataire, String categorie, Instant avant, int limite) {
        portee.appliquer(locataire);
        return routines.executer(Routine.ARCHIVER, new Lot(locataire, categorie, avant, limite));
    }

    @Override
    @Transactional
    public int disposer(LocataireId locataire, String categorie, Instant avant, int limite) {
        portee.appliquer(locataire);
        return routines.executer(Routine.DISPOSER, new Lot(locataire, categorie, avant, limite));
    }
}
