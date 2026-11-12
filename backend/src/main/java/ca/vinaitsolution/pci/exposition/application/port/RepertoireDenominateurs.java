package ca.vinaitsolution.pci.exposition.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import ca.vinaitsolution.pci.exposition.application.vue.PeriodeDenominateurVue;

/** Port publié aux autres modules (ST-08) : dénominateurs d'une installation sur une période, bornes incluses. */
public interface RepertoireDenominateurs {

    long patientsJours(LocataireId locataire, PeriodeDenominateurVue periode);

    /** Jours-exposition ou nombre d'expositions du type (UUID textuel) selon le mode du tenant ; jours si le type n'a pas de mode. */
    long exposition(LocataireId locataire, PeriodeDenominateurVue periode, String typeId);
}
