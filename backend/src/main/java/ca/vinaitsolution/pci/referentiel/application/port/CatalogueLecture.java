package ca.vinaitsolution.pci.referentiel.application.port;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.application.critere.CriteresLectureCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.CatalogueVue;
import ca.vinaitsolution.pci.referentiel.application.vue.CorrespondanceVue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;
import ca.vinaitsolution.pci.referentiel.domaine.entite.Correspondance;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CatalogueId;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CodeCatalogue;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Projections des catalogues du tenant ; « en vigueur » s'évalue au jour fourni par l'appelant. */
public interface CatalogueLecture {

    @ReferentielBorne
    List<CatalogueVue> catalogues(LocataireId locataire);

    Optional<CatalogueVue> catalogue(LocataireId locataire, CatalogueId id);

    Page<ValeurCatalogueVue> valeurs(LocataireId locataire, CriteresLectureCatalogue criteres, Pagination pagination);

    /** Valeurs d'un catalogue désigné par son code, par ordre d'affichage (les {@value ReferentielBorne#MAXIMUM} premières). */
    @ReferentielBorne
    List<ValeurCatalogueVue> valeursParCode(LocataireId locataire, CodeCatalogue catalogue, LocalDate aujourdhui);

    Page<CorrespondanceVue> correspondances(LocataireId locataire, CriteresLectureCatalogue criteres,
                                            Pagination pagination);

    /** Valeur cible de la correspondance en vigueur le jour {@code jour} pour cette origine, dans le catalogue de ce code. */
    Optional<ValeurCatalogueVue> resoudre(LocataireId locataire, CodeCatalogue catalogue, Correspondance.Origine origine,
                                          LocalDate jour);
}
