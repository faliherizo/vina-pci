package ca.vinaitsolution.pci.referentiel.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.application.critere.CriteresLectureCatalogue;
import ca.vinaitsolution.pci.referentiel.application.port.CatalogueLecture;
import ca.vinaitsolution.pci.referentiel.application.vue.CatalogueVue;
import ca.vinaitsolution.pci.referentiel.application.vue.CorrespondanceVue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;
import ca.vinaitsolution.pci.referentiel.domaine.entite.Catalogue;
import ca.vinaitsolution.pci.referentiel.domaine.entite.Correspondance;
import ca.vinaitsolution.pci.referentiel.domaine.entite.ValeurCatalogue;
import ca.vinaitsolution.pci.referentiel.domaine.port.CatalogueRepository;
import ca.vinaitsolution.pci.referentiel.domaine.port.CorrespondanceRepository;
import ca.vinaitsolution.pci.referentiel.domaine.port.ValeurCatalogueRepository;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CatalogueId;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CodeCatalogue;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CodeValeur;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.CorrespondanceId;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.ValeurCatalogueId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contrat du port de lecture des catalogues (ST-70 c), exécuté contre PostgreSQL et SQL Server : tri et pagination côté base,
 * filtre facultatif de date (fin d'effet exclue), « en vigueur » au jour demandé, résolution d'un code source, isolement du tenant.
 */
public interface CatalogueLectureContrat {

    LocalDate RETRAIT = LocalDate.parse("2026-01-01");
    LocalDate AUJOURDHUI = LocalDate.parse("2026-06-01");

    CatalogueLecture lecture();

    CatalogueRepository catalogues();

    ValeurCatalogueRepository valeurs();

    CorrespondanceRepository correspondances();

    @Test
    default void doitListerLesCataloguesDuTenantParCodeAvecLeursLibelles() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        catalogues().ajouter(CatalogueFabrique.catalogue(locataire, "sexe"));
        catalogues().ajouter(new Catalogue(new CatalogueId(UUID.randomUUID()), locataire, new CodeCatalogue("pathogene"),
                CatalogueFabrique.libelles("Pathogènes à déclaration")));
        catalogues().ajouter(CatalogueFabrique.catalogue(new LocataireId(UUID.randomUUID()), "autre"));

        // Act
        List<CatalogueVue> lus = lecture().catalogues(locataire);

        // Assert
        assertThat(lus).extracting(CatalogueVue::code).containsExactly("pathogene", "sexe");
        assertThat(lus.getFirst().libelles()).isEqualTo(Map.of("fr-CA", "Pathogènes à déclaration"));
    }

    @Test
    default void doitPaginerLesValeursParOrdrePuisCode() {
        // Arrange
        Catalogue catalogue = catalogue("organisme");
        ajouter(catalogue, "C", 1);
        ajouter(catalogue, "B", 2);
        ajouter(catalogue, "A", 1);

        // Act
        Page<ValeurCatalogueVue> page = lecture().valeurs(catalogue.locataire(), toutes(catalogue), new Pagination(1, 2));

        // Assert
        assertThat(page.elements()).extracting(ValeurCatalogueVue::code).containsExactly("A", "C");
        assertThat(page.total()).isEqualTo(3);
    }

    @Test
    default void doitNeRendreQueLesValeursEnVigueurALaDateDemandee() {
        // Arrange
        Catalogue catalogue = catalogue("organisme");
        ajouter(catalogue, "SARM", 0);
        ValeurCatalogue retiree = ajouter(catalogue, "ERV", 0);
        retiree.retirer(RETRAIT);
        valeurs().mettreAJour(retiree);
        var criteres = new CriteresLectureCatalogue(catalogue.id(), Optional.of(RETRAIT), AUJOURDHUI);

        // Act
        Page<ValeurCatalogueVue> page = lecture().valeurs(catalogue.locataire(), criteres, new Pagination(1, 20));

        // Assert
        assertThat(page.elements()).extracting(ValeurCatalogueVue::code).containsExactly("SARM");
        assertThat(page.total()).isEqualTo(1);
    }

    @Test
    default void doitTenirUneValeurRetireeOuSuspenduePourHorsVigueur() {
        // Arrange
        Catalogue catalogue = catalogue("organisme");
        ajouter(catalogue, "SARM", 0);
        ValeurCatalogue retiree = ajouter(catalogue, "ERV", 1);
        retiree.retirer(RETRAIT);
        valeurs().mettreAJour(retiree);
        ValeurCatalogue suspendue = ajouter(catalogue, "CPE", 2);
        suspendue.suspendre();
        valeurs().mettreAJour(suspendue);

        // Act
        List<ValeurCatalogueVue> lues = lecture().valeursBornees(catalogue.locataire(), catalogue.id(), AUJOURDHUI);

        // Assert
        assertThat(lues).extracting(ValeurCatalogueVue::code).containsExactly("SARM", "ERV", "CPE");
        assertThat(lues).extracting(ValeurCatalogueVue::estEnVigueur).containsExactly(true, false, false);
        assertThat(lues).extracting(ValeurCatalogueVue::estSuspendue).containsExactly(false, false, true);
    }

    @Test
    default void doitListerLesCorrespondancesAvecLeCodeDeLeurCible() {
        // Arrange
        Catalogue catalogue = catalogue("organisme");
        ValeurCatalogue sarm = ajouter(catalogue, "SARM", 0);
        Correspondance ancienne = correspondre(sarm, "MRSA");
        correspondances().remplacer(ancienne, ancienne.remplacerPar(sarm, new CorrespondanceId(UUID.randomUUID()), RETRAIT));
        correspondre(sarm, "ARSM");

        // Act
        Page<CorrespondanceVue> page = lecture().correspondances(catalogue.locataire(), toutes(catalogue), new Pagination(1, 20));

        // Assert
        assertThat(page.elements()).extracting(CorrespondanceVue::codeSource).containsExactly("ARSM", "MRSA", "MRSA");
        assertThat(page.elements()).extracting(CorrespondanceVue::effetDu)
                .containsExactly(CatalogueFabrique.DEBUT, RETRAIT, CatalogueFabrique.DEBUT);
        assertThat(page.elements()).extracting(CorrespondanceVue::estEnVigueur).containsExactly(true, true, false);
        assertThat(page.elements()).extracting(CorrespondanceVue::codeValeur).containsOnly("SARM");
        assertThat(page.total()).isEqualTo(3);
    }

    @Test
    default void doitNeRendreQueLesCorrespondancesEnVigueurALaDateDemandee() {
        // Arrange
        Catalogue catalogue = catalogue("organisme");
        ValeurCatalogue sarm = ajouter(catalogue, "SARM", 0);
        Correspondance ancienne = correspondre(sarm, "MRSA");
        correspondances().remplacer(ancienne, ancienne.remplacerPar(sarm, new CorrespondanceId(UUID.randomUUID()), RETRAIT));
        var criteres = new CriteresLectureCatalogue(catalogue.id(), Optional.of(RETRAIT.minusDays(1)), AUJOURDHUI);

        // Act
        Page<CorrespondanceVue> page = lecture().correspondances(catalogue.locataire(), criteres, new Pagination(1, 20));

        // Assert
        assertThat(page.elements()).extracting(CorrespondanceVue::effetAu).containsExactly(Optional.of(RETRAIT));
        assertThat(page.total()).isEqualTo(1);
    }

    @Test
    default void doitResoudreLeCodeSourceAuJourDemande() {
        // Arrange
        Catalogue catalogue = catalogue("organisme");
        ValeurCatalogue sarm = ajouter(catalogue, "SARM", 0);
        correspondre(sarm, "MRSA");

        // Act
        Optional<ValeurCatalogueVue> resolue = lecture().resoudre(catalogue.locataire(), catalogue.code(),
                CatalogueFabrique.origine("SIL-P", "MRSA"), AUJOURDHUI);

        // Assert
        assertThat(resolue).get().extracting(ValeurCatalogueVue::id).isEqualTo(sarm.id().valeur());
    }

    @Test
    default void doitNeRienResoudreAvantLEffetNiDansUnAutreTenant() {
        // Arrange
        Catalogue catalogue = catalogue("organisme");
        correspondre(ajouter(catalogue, "SARM", 0), "MRSA");

        // Act
        Optional<ValeurCatalogueVue> avant = lecture().resoudre(catalogue.locataire(), catalogue.code(),
                CatalogueFabrique.origine("SIL-P", "MRSA"), CatalogueFabrique.DEBUT.minusDays(1));

        // Assert
        assertThat(avant).isEmpty();
        assertThat(lecture().resoudre(new LocataireId(UUID.randomUUID()), catalogue.code(),
                CatalogueFabrique.origine("SIL-P", "MRSA"), AUJOURDHUI)).isEmpty();
        assertThat(lecture().catalogue(new LocataireId(UUID.randomUUID()), catalogue.id())).isEmpty();
    }

    private Catalogue catalogue(String code) {
        Catalogue catalogue = CatalogueFabrique.catalogue(new LocataireId(UUID.randomUUID()), code);
        catalogues().ajouter(catalogue);
        return catalogue;
    }

    private ValeurCatalogue ajouter(Catalogue catalogue, String code, int ordre) {
        ValeurCatalogue valeur = catalogue.ajouterValeur(new ValeurCatalogueId(UUID.randomUUID()), new CodeValeur(code),
                CatalogueFabrique.presentation(code, ordre), CatalogueFabrique.DEBUT);
        valeurs().ajouter(valeur);
        return valeur;
    }

    private Correspondance correspondre(ValeurCatalogue cible, String codeSource) {
        Correspondance correspondance = CatalogueFabrique.correspondance(cible, CatalogueFabrique.origine("SIL-P", codeSource));
        correspondances().ajouter(correspondance);
        return correspondance;
    }

    private static CriteresLectureCatalogue toutes(Catalogue catalogue) {
        return new CriteresLectureCatalogue(catalogue.id(), Optional.empty(), AUJOURDHUI);
    }
}
