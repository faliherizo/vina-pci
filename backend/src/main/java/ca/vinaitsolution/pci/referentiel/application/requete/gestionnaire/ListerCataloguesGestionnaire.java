package ca.vinaitsolution.pci.referentiel.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.referentiel.application.port.CatalogueLecture;
import ca.vinaitsolution.pci.referentiel.application.requete.ListerCataloguesRequete;
import ca.vinaitsolution.pci.referentiel.application.vue.CatalogueVue;

import java.util.List;

public class ListerCataloguesGestionnaire {

    private final CatalogueLecture lecture;

    public ListerCataloguesGestionnaire(CatalogueLecture lecture) {
        this.lecture = lecture;
    }

    @ReferentielBorne
    public List<CatalogueVue> traiter(ListerCataloguesRequete requete) {
        return lecture.catalogues(requete.locataire());
    }
}
