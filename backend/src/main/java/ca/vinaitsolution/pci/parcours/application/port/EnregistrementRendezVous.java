package ca.vinaitsolution.pci.parcours.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.vue.RendezVousRecuVue;

/**
 * Port publié aux autres modules (ST-51) : un rendez-vous reçu d'un système source crée, déplace ou annule le rendez-vous de même
 * identité dans le tenant, et signale un porteur attendu au plus une fois par version. Rend vrai si le rendez-vous a changé (le
 * message est alors traité), faux s'il est identique ou si l'annulation vise un rendez-vous inconnu ou déjà annulé. Un rendez-vous
 * connu pour un autre patient est refusé ({@code parcours.rendez-vous.autre-patient}).
 */
public interface EnregistrementRendezVous {

    boolean recevoir(LocataireId locataire, RendezVousRecuVue rendezVous);
}
