package ca.vinaitsolution.pci.incident.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.incident.application.port.EvenementSecuriteLecture;
import ca.vinaitsolution.pci.incident.application.requete.ListerEvenementsSecuriteRequete;
import ca.vinaitsolution.pci.incident.application.vue.EvenementSecuriteVue;

/** Registre des événements de sécurité, paginé côté serveur (ST-12 a, règle 5). */
public class ListerEvenementsSecuriteGestionnaire {

    private final EvenementSecuriteLecture lecture;

    public ListerEvenementsSecuriteGestionnaire(EvenementSecuriteLecture lecture) {
        this.lecture = lecture;
    }

    public Page<EvenementSecuriteVue> traiter(ListerEvenementsSecuriteRequete requete) {
        return lecture.lister(requete.locataire(), requete.pagination());
    }
}
