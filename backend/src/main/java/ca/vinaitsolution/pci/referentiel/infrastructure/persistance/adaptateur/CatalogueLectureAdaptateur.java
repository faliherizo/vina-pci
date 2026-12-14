package ca.vinaitsolution.pci.referentiel.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.referentiel.application.critere.CriteresLectureCatalogue;
import ca.vinaitsolution.pci.referentiel.application.port.CatalogueLecture;
import ca.vinaitsolution.pci.referentiel.application.vue.CatalogueVue;
import ca.vinaitsolution.pci.referentiel.application.vue.CorrespondanceVue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;
import ca.vinaitsolution.pci.referentiel.domaine.entite.Correspondance;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CatalogueId;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CodeCatalogue;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.depot.LectureCataloguesDepot;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.depot.ValeurCatalogueDepot;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.jpa.CatalogueJpa;
import ca.vinaitsolution.pci.referentiel.infrastructure.persistance.mappeur.CatalogueMappeur;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class CatalogueLectureAdaptateur implements CatalogueLecture {

    private static final Sort ORDRE_DES_VALEURS = Sort.by("ordre", "code");

    private final LectureCataloguesDepot depots;
    private final PorteeLocataire portee;
    private final CatalogueMappeur mappeur;

    public CatalogueLectureAdaptateur(LectureCataloguesDepot depots, PorteeLocataire portee, CatalogueMappeur mappeur) {
        this.depots = depots;
        this.portee = portee;
        this.mappeur = mappeur;
    }

    @Override
    @ReferentielBorne
    @Transactional(readOnly = true)
    public List<CatalogueVue> catalogues(LocataireId locataire) {
        portee.appliquer(locataire);
        return depots.catalogues().findByLocataireIdOrderByCodeAsc(locataire.valeur(), Limit.of(ReferentielBorne.MAXIMUM)).stream()
                .map(mappeur::vue).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CatalogueVue> catalogue(LocataireId locataire, CatalogueId id) {
        portee.appliquer(locataire);
        return depots.catalogues().findById(new CatalogueJpa.Cle(locataire.valeur(), id.valeur())).map(mappeur::vue);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ValeurCatalogueVue> valeurs(LocataireId locataire, CriteresLectureCatalogue criteres, Pagination pagination) {
        portee.appliquer(locataire);
        UUID catalogue = criteres.catalogue().valeur();
        PageRequest page = PageRequest.of(pagination.page() - 1, pagination.taille(), ORDRE_DES_VALEURS);
        var lues = criteres.enVigueurLe()
                .map(date -> depots.valeurs().enVigueurLe(locataire.valeur(), catalogue, date, page))
                .orElseGet(() -> depots.valeurs().findByLocataireIdAndCatalogueId(locataire.valeur(), catalogue, page));
        return new Page<>(lues.stream().map(ligne -> mappeur.vue(ligne, criteres.aujourdhui())).toList(), pagination.page(),
                pagination.taille(), lues.getTotalElements());
    }

    @Override
    @ReferentielBorne
    @Transactional(readOnly = true)
    public List<ValeurCatalogueVue> valeursBornees(LocataireId locataire, CatalogueId catalogue, LocalDate aujourdhui) {
        portee.appliquer(locataire);
        return depots.valeurs().findByLocataireIdAndCatalogueIdOrderByOrdreAscCodeAsc(locataire.valeur(), catalogue.valeur(),
                Limit.of(ReferentielBorne.MAXIMUM)).stream().map(ligne -> mappeur.vue(ligne, aujourdhui)).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CorrespondanceVue> correspondances(LocataireId locataire, CriteresLectureCatalogue criteres, Pagination pagination) {
        portee.appliquer(locataire);
        UUID catalogue = criteres.catalogue().valeur();
        PageRequest page = PageRequest.of(pagination.page() - 1, pagination.taille());
        var lues = criteres.enVigueurLe()
                .map(date -> depots.correspondances().enVigueurLe(locataire.valeur(), catalogue, date, page))
                .orElseGet(() -> depots.correspondances().correspondances(locataire.valeur(), catalogue, page));
        return new Page<>(lues.stream().map(ligne -> CatalogueMappeur.vue(ligne, criteres.aujourdhui())).toList(), pagination.page(),
                pagination.taille(), lues.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ValeurCatalogueVue> resoudre(LocataireId locataire, CodeCatalogue catalogue, Correspondance.Origine origine,
                                                 LocalDate jour) {
        portee.appliquer(locataire);
        return depots.valeurs().resoudre(new ValeurCatalogueDepot.Resolution(locataire.valeur(), catalogue.valeur(),
                origine.systeme().valeur(), origine.code().valeur(), jour)).map(ligne -> mappeur.vue(ligne, jour));
    }
}
