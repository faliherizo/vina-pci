package ca.vinaitsolution.pci.evenement.domaine.port;

import ca.vinaitsolution.pci.evenement.domaine.entite.EvenementPatient;

/** Événements de la fiche patient : ajout seul (EF-018). */
public interface EvenementRepository {

    void ajouter(EvenementPatient evenement);
}
