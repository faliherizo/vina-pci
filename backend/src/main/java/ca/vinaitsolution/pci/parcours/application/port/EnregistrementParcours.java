package ca.vinaitsolution.pci.parcours.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.vue.AdmissionVue;
import ca.vinaitsolution.pci.parcours.application.vue.PassageVue;

/** Port publié aux autres modules (ST-01) : admettre, transférer, faire sortir ; refus métier propagés (codes stables). */
public interface EnregistrementParcours {

    void admettre(LocataireId locataire, AdmissionVue admission);

    /** Transfert si le passage porte une unité, sortie sinon. */
    void passer(LocataireId locataire, PassageVue passage);
}
