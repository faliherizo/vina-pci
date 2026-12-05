package ca.vinaitsolution.pci.extraction.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.extraction.application.port.ClesExtractionLecture;
import ca.vinaitsolution.pci.extraction.application.requete.ListerClesExtractionRequete;
import ca.vinaitsolution.pci.extraction.application.vue.EtatCleExtractionVue;
import ca.vinaitsolution.pci.extraction.domaine.valeur.EtatCle;

import java.time.Instant;

/** Clés de la personne connectée seulement (ST-45) ; aucune personne ne voit les clés d'une autre. */
public class ListerClesExtractionGestionnaire {

    private final ClesExtractionLecture lecture;
    private final Horloge horloge;

    public ListerClesExtractionGestionnaire(ClesExtractionLecture lecture, Horloge horloge) {
        this.lecture = lecture;
        this.horloge = horloge;
    }

    public Page<EtatCleExtractionVue> traiter(ListerClesExtractionRequete requete) {
        Instant instant = horloge.maintenant();
        return lecture.duProprietaire(requete.locataire(), requete.proprietaire(), requete.pagination())
                .convertir(cle -> new EtatCleExtractionVue(cle, EtatCle.de(cle.expireLe(), cle.revoqueeLe(), instant)));
    }
}
