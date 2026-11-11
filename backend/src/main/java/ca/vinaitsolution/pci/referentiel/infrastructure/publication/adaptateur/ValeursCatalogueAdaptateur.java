package ca.vinaitsolution.pci.referentiel.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.application.port.CatalogueLecture;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CodeCatalogue;
import org.springframework.stereotype.Component;

import java.util.List;

/** Implémente le port publié aux autres modules ; la vigueur s'évalue au jour de l'horloge de la plateforme. */
@Component
public class ValeursCatalogueAdaptateur implements ValeursCatalogue {

    private final CatalogueLecture lecture;
    private final Horloge horloge;

    public ValeursCatalogueAdaptateur(CatalogueLecture lecture, Horloge horloge) {
        this.lecture = lecture;
        this.horloge = horloge;
    }

    @Override
    @ReferentielBorne
    public List<ValeurCatalogueVue> valeurs(LocataireId locataire, String codeCatalogue) {
        return lecture.valeursParCode(locataire, new CodeCatalogue(codeCatalogue), horloge.aujourdhui());
    }
}
