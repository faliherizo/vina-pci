package ca.vinaitsolution.pci.locataire.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.locataire.application.port.ArretsEnVigueurLecture;
import ca.vinaitsolution.pci.locataire.application.requete.LireArretsEnVigueurRequete;
import ca.vinaitsolution.pci.locataire.application.vue.ArretEnVigueurVue;

import java.util.List;

/** Bandeau d'arrêt (ST-41, règle 5) : avis en vigueur pour le tenant de la session, à l'heure de la plateforme. */
public class LireArretsEnVigueurGestionnaire {

    private final ArretsEnVigueurLecture lecture;
    private final Horloge horloge;

    public LireArretsEnVigueurGestionnaire(ArretsEnVigueurLecture lecture, Horloge horloge) {
        this.lecture = lecture;
        this.horloge = horloge;
    }

    @ReferentielBorne
    public List<ArretEnVigueurVue> traiter(LireArretsEnVigueurRequete requete) {
        return lecture.enVigueur(requete.locataire(), horloge.maintenant());
    }
}
