package ca.vinaitsolution.pci.parcours.application.port;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.critere.CriteresRendezVousAttendus;
import ca.vinaitsolution.pci.parcours.application.vue.RendezVousAttenduVue;

/**
 * Lecture des porteurs attendus en clinique (ST-51) : rendez-vous prévus, dont la version courante a été signalée, débutant à partir
 * du jour donné, triés par début puis identifiant.
 */
public interface RendezVousLecture {

    Page<RendezVousAttenduVue> attendus(LocataireId locataire, CriteresRendezVousAttendus criteres);
}
