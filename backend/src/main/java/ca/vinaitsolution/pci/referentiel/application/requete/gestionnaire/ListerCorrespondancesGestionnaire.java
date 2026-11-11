package ca.vinaitsolution.pci.referentiel.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.referentiel.application.critere.CriteresLectureCatalogue;
import ca.vinaitsolution.pci.referentiel.application.port.CatalogueLecture;
import ca.vinaitsolution.pci.referentiel.application.requete.ListerCorrespondancesRequete;
import ca.vinaitsolution.pci.referentiel.application.vue.CorrespondanceVue;
import ca.vinaitsolution.pci.referentiel.domaine.exception.CatalogueIntrouvable;

/** Correspondances d'un catalogue, historique compris ; un catalogue d'un autre tenant répond 404 (CA-8). */
public class ListerCorrespondancesGestionnaire {

    private final CatalogueLecture lecture;
    private final Horloge horloge;

    public ListerCorrespondancesGestionnaire(CatalogueLecture lecture, Horloge horloge) {
        this.lecture = lecture;
        this.horloge = horloge;
    }

    public Page<CorrespondanceVue> traiter(ListerCorrespondancesRequete requete) {
        lecture.catalogue(requete.locataire(), requete.catalogue()).orElseThrow(CatalogueIntrouvable::new);
        return lecture.correspondances(requete.locataire(),
                new CriteresLectureCatalogue(requete.catalogue(), requete.enVigueurLe(), horloge.aujourdhui()),
                requete.pagination());
    }
}
