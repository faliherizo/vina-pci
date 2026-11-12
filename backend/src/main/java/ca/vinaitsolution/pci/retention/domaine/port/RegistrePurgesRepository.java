package ca.vinaitsolution.pci.retention.domaine.port;

import ca.vinaitsolution.pci.retention.domaine.entite.Purge;

/** Registre des purges, en ajout seul. */
public interface RegistrePurgesRepository {

    void consigner(Purge purge);
}
