package ca.vinaitsolution.pci.surveillance.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** Port publié aux autres modules (ST-05) : un portage peut citer le cas de surveillance qui le fonde. */
public interface RepertoireCas {

    /** Le cas de cet identifiant (UUID textuel) concerne-t-il ce patient (UUID textuel) du tenant ? */
    boolean concerne(LocataireId locataire, String casId, String patientId);
}
