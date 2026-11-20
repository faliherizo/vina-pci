package ca.vinaitsolution.pci.parcours.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.vue.AdmissionVue;
import ca.vinaitsolution.pci.parcours.application.vue.AnnulationVue;
import ca.vinaitsolution.pci.parcours.application.vue.CompletionVue;
import ca.vinaitsolution.pci.parcours.application.vue.PassageVue;

/** Port publié aux autres modules (ST-01, ST-04) : admettre, transférer, faire sortir, annuler ; refus métier propagés. */
public interface EnregistrementParcours {

    void admettre(LocataireId locataire, AdmissionVue admission);

    /** Transfert si le passage porte une unité, sortie sinon. */
    void passer(LocataireId locataire, PassageVue passage);

    /** Annule le dernier transfert ({@code TRANSFERT}, A12) ou la sortie ({@code SORTIE}, A13) du séjour. */
    void annuler(LocataireId locataire, AnnulationVue annulation);

    /** ST-16 a : complète le contexte clinique du séjour ; faux si le séjour est inconnu (le message est alors sans effet). */
    boolean completer(LocataireId locataire, CompletionVue completion);
}
