package ca.vinaitsolution.pci.locataire.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.port.ArretsEnVigueurLecture;
import ca.vinaitsolution.pci.locataire.application.port.AvisArretLecture;
import ca.vinaitsolution.pci.locataire.application.vue.ArretEnVigueurVue;
import ca.vinaitsolution.pci.locataire.application.vue.AvisArretVue;
import ca.vinaitsolution.pci.locataire.domaine.entite.AvisArret;
import ca.vinaitsolution.pci.locataire.domaine.exception.AvisArretIntrouvable;
import ca.vinaitsolution.pci.locataire.domaine.port.AvisArretRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Contrat des avis d'arrêt (ST-41), exécuté contre la doublure et contre PostgreSQL sous le rôle applicatif (LSP) : console en portée
 * plateforme, bandeau en portée du tenant (R-5, R-6). La base est partagée : chaque test filtre sur ses propres avis.
 */
public interface AvisArretContrat {

    AvisArretRepository avis();

    AvisArretLecture console();

    ArretsEnVigueurLecture bandeau();

    /** Tenant inscrit au registre, propre à l'appel. */
    LocataireId tenantInscrit();

    @Test
    default void doitRelireUnAvisPublie() {
        // Arrange
        AvisArret publie = ArretFabrique.publie(ArretFabrique.pour(tenantInscrit(), tenantInscrit()));
        avis().ajouter(publie);

        // Act
        Optional<AvisArret> relu = avis().charger(publie.id());

        // Assert
        assertThat(relu).get().usingRecursiveComparison().isEqualTo(publie);
    }

    @Test
    default void doitEnregistrerLeRetraitSansToucherAuContenu() {
        // Arrange
        AvisArret publie = ArretFabrique.publie(ArretFabrique.pourTous());
        avis().ajouter(publie);
        publie.retirer(ArretFabrique.PUBLICATION.plusSeconds(3600));

        // Act
        avis().mettreAJour(publie);

        // Assert
        assertThat(avis().charger(publie.id())).get().usingRecursiveComparison().isEqualTo(publie);
    }

    @Test
    default void doitRefuserDeMettreAJourUnAvisAbsent() {
        // Arrange
        AvisArret jamaisAjoute = ArretFabrique.publie(ArretFabrique.pourTous());

        // Act & Assert
        assertThatExceptionOfType(AvisArretIntrouvable.class).isThrownBy(() -> avis().mettreAJour(jamaisAjoute));
    }

    @Test
    default void doitListerLAvisDansLaConsoleAvecSesTenantsTries() {
        // Arrange
        LocataireId premier = tenantInscrit();
        LocataireId second = tenantInscrit();
        AvisArret publie = ArretFabrique.publie(ArretFabrique.pour(premier, second));
        avis().ajouter(publie);

        // Act
        List<AvisArretVue> vues = console().lister(new Pagination(1, Pagination.TAILLE_MAXIMALE)).elements();

        // Assert
        assertThat(vues).filteredOn(vue -> vue.id().equals(publie.id().valeur())).singleElement().satisfies(vue -> {
            assertThat(vue.periode()).isEqualTo(new AvisArretVue.Periode(ArretFabrique.DEBUT, ArretFabrique.FIN));
            assertThat(vue.message()).isEqualTo(new AvisArretVue.Message("Mise à jour de la plateforme", "Platform update"));
            assertThat(vue.cible().estTousLesLocataires()).isFalse();
            assertThat(vue.cible().locataires()).containsExactlyInAnyOrder(premier.valeur(), second.valeur()).isSorted();
            assertThat(vue.publieLe()).isEqualTo(ArretFabrique.PUBLICATION);
            assertThat(vue.retireLe()).isEmpty();
        });
    }

    @Test
    default void doitMontrerLAvisAuxSeulsTenantsVises() {
        // Arrange
        LocataireId vise = tenantInscrit();
        LocataireId autre = tenantInscrit();
        AvisArret publie = ArretFabrique.publie(ArretFabrique.pour(vise));
        avis().ajouter(publie);

        // Act
        List<ArretEnVigueurVue> duVise = bandeau().enVigueur(vise, ArretFabrique.PUBLICATION);

        // Assert
        assertThat(duVise).filteredOn(vue -> vue.id().equals(publie.id().valeur())).containsExactly(new ArretEnVigueurVue(
                publie.id().valeur(), ArretFabrique.DEBUT, ArretFabrique.FIN, "Mise à jour de la plateforme", "Platform update"));
        assertThat(bandeau().enVigueur(autre, ArretFabrique.PUBLICATION)).extracting(ArretEnVigueurVue::id)
                .doesNotContain(publie.id().valeur());
    }

    @Test
    default void doitMontrerAChaqueTenantUnAvisPourTous() {
        // Arrange
        AvisArret publie = ArretFabrique.publie(ArretFabrique.pourTous());
        avis().ajouter(publie);

        // Act
        List<ArretEnVigueurVue> vues = bandeau().enVigueur(tenantInscrit(), ArretFabrique.DEBUT);

        // Assert
        assertThat(vues).extracting(ArretEnVigueurVue::id).contains(publie.id().valeur());
    }

    @Test
    default void doitRetirerDuBandeauUnAvisRetireOuTermine() {
        // Arrange
        LocataireId vise = tenantInscrit();
        AvisArret retire = ArretFabrique.publie(ArretFabrique.pour(vise));
        avis().ajouter(retire);
        retire.retirer(ArretFabrique.PUBLICATION.plusSeconds(60));
        avis().mettreAJour(retire);
        AvisArret termine = ArretFabrique.publie(ArretFabrique.pour(vise));
        avis().ajouter(termine);

        // Act
        List<ArretEnVigueurVue> aLaFin = bandeau().enVigueur(vise, ArretFabrique.FIN);

        // Assert
        assertThat(aLaFin).isEmpty();
        assertThat(bandeau().enVigueur(vise, ArretFabrique.PUBLICATION.plusSeconds(120))).extracting(ArretEnVigueurVue::id)
                .containsExactly(termine.id().valeur());
        assertThat(bandeau().enVigueur(vise, ArretFabrique.PUBLICATION.minusSeconds(1))).isEmpty();
    }
}
