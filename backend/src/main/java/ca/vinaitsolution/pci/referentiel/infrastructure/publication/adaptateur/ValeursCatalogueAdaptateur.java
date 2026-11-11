package ca.vinaitsolution.pci.referentiel.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.application.port.CatalogueLecture;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;
import ca.vinaitsolution.pci.referentiel.application.vue.CatalogueVue;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CatalogueId;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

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
    public List<CatalogueVue> catalogues(LocataireId locataire) {
        return lecture.catalogues(locataire);
    }

    @Override
    public Optional<CatalogueVue> catalogue(LocataireId locataire, String catalogueId) {
        return lecture.catalogue(locataire, new CatalogueId(UUID.fromString(catalogueId)));
    }

    @Override
    @ReferentielBorne
    public List<ValeurCatalogueVue> valeurs(LocataireId locataire, String catalogueId) {
        return lecture.valeursBornees(locataire, new CatalogueId(UUID.fromString(catalogueId)), horloge.aujourdhui());
    }
}
