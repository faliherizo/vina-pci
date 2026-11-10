package ca.vinaitsolution.pci.patient.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.domaine.valeur.InstallationRef;

/** Installations du tenant (module organisation), vues par le module patient. */
public interface InstallationsPatient {

    /** Vrai si l'installation existe dans le tenant et est active aujourd'hui. */
    boolean estActive(LocataireId locataire, InstallationRef installation);
}
