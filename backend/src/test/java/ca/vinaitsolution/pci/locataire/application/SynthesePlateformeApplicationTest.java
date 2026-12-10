package ca.vinaitsolution.pci.locataire.application;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.critere.CriteresRegistre;
import ca.vinaitsolution.pci.locataire.application.port.ModulesConnus;
import ca.vinaitsolution.pci.locataire.application.requete.LireSynthesePlateformeRequete;
import ca.vinaitsolution.pci.locataire.application.requete.ListerLocatairesDuModuleRequete;
import ca.vinaitsolution.pci.locataire.application.requete.ListerLocatairesRequete;
import ca.vinaitsolution.pci.locataire.application.requete.gestionnaire.LireSynthesePlateformeGestionnaire;
import ca.vinaitsolution.pci.locataire.application.requete.gestionnaire.ListerLocatairesDuModuleGestionnaire;
import ca.vinaitsolution.pci.locataire.application.requete.gestionnaire.ListerLocatairesGestionnaire;
import ca.vinaitsolution.pci.locataire.application.vue.AdoptionModuleVue;
import ca.vinaitsolution.pci.locataire.application.vue.LocataireModuleVue;
import ca.vinaitsolution.pci.locataire.application.vue.LocataireVue;
import ca.vinaitsolution.pci.locataire.application.vue.SynthesePlateformeVue;
import ca.vinaitsolution.pci.locataire.domaine.exception.ModuleIntrouvable;
import ca.vinaitsolution.pci.locataire.domaine.politique.PolitiqueActivationModules;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CodeModule;
import ca.vinaitsolution.pci.locataire.doublure.RegistreLocatairesMemoire;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Vue d'ensemble de la console, tenants vus depuis un module, registre filtré (ST-65, CA-1 à CA-3). */
class SynthesePlateformeApplicationTest {

    private static final CodeModule SURVEILLANCE = new CodeModule("surveillance");
    private static final CodeModule ALERTE = new CodeModule("alerte");
    private static final CodeModule ECLOSION = new CodeModule("eclosion");
    private static final CodeModule IDENTITE = new CodeModule("identite");
    private static final ModulesConnus CONNUS = () -> new PolitiqueActivationModules(Set.of(SURVEILLANCE, ALERTE, ECLOSION, IDENTITE),
            Set.of(IDENTITE), Map.of(ALERTE, Set.of(SURVEILLANCE), ECLOSION, Set.of(SURVEILLANCE)));

    private final RegistreLocatairesMemoire registre = new RegistreLocatairesMemoire();

    @Test
    void doitDecompterLesTenantsEtLAdoptionDeChaqueModule() {
        // Arrange
        registre.inscrire("cisss-a", "CISSS A", true, Set.of());
        registre.inscrire("cisss-b", "CISSS B", true, Set.of("alerte", "eclosion", "surveillance"));
        registre.inscrire("cisss-c", "CISSS C", false, Set.of("alerte"));

        // Act
        SynthesePlateformeVue synthese = new LireSynthesePlateformeGestionnaire(registre, CONNUS).traiter(new LireSynthesePlateformeRequete());

        // Assert
        assertThat(synthese.locataires()).isEqualTo(3);
        assertThat(synthese.actifs()).isEqualTo(2);
        assertThat(synthese.suspendus()).isEqualTo(1);
        assertThat(synthese.modules()).containsExactly(
                new AdoptionModuleVue("alerte", false, List.of("surveillance"), List.of(), 1),
                new AdoptionModuleVue("eclosion", false, List.of("surveillance"), List.of(), 2),
                new AdoptionModuleVue("identite", true, List.of(), List.of(), 3),
                new AdoptionModuleVue("surveillance", false, List.of(), List.of("alerte", "eclosion"), 2));
    }

    @Test
    void doitParcourirTousLesLotsDuRegistre() {
        // Arrange
        registre.inscrireActifs(Pagination.TAILLE_MAXIMALE + 5);

        // Act
        SynthesePlateformeVue synthese = new LireSynthesePlateformeGestionnaire(registre, CONNUS).traiter(new LireSynthesePlateformeRequete());

        // Assert
        assertThat(synthese.locataires()).isEqualTo(Pagination.TAILLE_MAXIMALE + 5);
        assertThat(synthese.actifs()).isEqualTo(Pagination.TAILLE_MAXIMALE + 5);
    }

    @Test
    void doitRendreUneSyntheseVideSansTenant() {
        // Act
        SynthesePlateformeVue synthese = new LireSynthesePlateformeGestionnaire(registre, CONNUS).traiter(new LireSynthesePlateformeRequete());

        // Assert
        assertThat(synthese.locataires()).isZero();
        assertThat(synthese.modules()).extracting(AdoptionModuleVue::locatairesActifs).containsOnly(0L);
    }

    @Test
    void doitRendreLEtatDuModuleChezChaqueTenantPagine() {
        // Arrange
        LocataireId a = registre.inscrire("cisss-a", "CISSS A", true, Set.of("alerte"));
        LocataireId b = registre.inscrire("cisss-b", "CISSS B", false, Set.of());
        registre.inscrire("cisss-c", "CISSS C", true, Set.of());
        ListerLocatairesDuModuleGestionnaire liste = new ListerLocatairesDuModuleGestionnaire(registre, CONNUS);

        // Act
        Page<LocataireModuleVue> page = liste.traiter(new ListerLocatairesDuModuleRequete("alerte", new Pagination(1, 2)));

        // Assert
        assertThat(page.elements()).containsExactly(new LocataireModuleVue(a.valeur(), "cisss-a", "CISSS A", true, false),
                new LocataireModuleVue(b.valeur(), "cisss-b", "CISSS B", false, true));
        assertThat(page.total()).isEqualTo(3);
    }

    @Test
    void doitTenirLeSocleActifChezTousLesTenants() {
        // Arrange
        registre.inscrire("cisss-a", "CISSS A", true, Set.of("identite"));
        ListerLocatairesDuModuleGestionnaire liste = new ListerLocatairesDuModuleGestionnaire(registre, CONNUS);

        // Act
        Page<LocataireModuleVue> page = liste.traiter(new ListerLocatairesDuModuleRequete("identite", new Pagination(1, 10)));

        // Assert
        assertThat(page.elements()).extracting(LocataireModuleVue::estModuleActif).containsExactly(true);
    }

    @Test
    void doitRefuserUnModuleInconnu() {
        // Arrange
        ListerLocatairesDuModuleGestionnaire liste = new ListerLocatairesDuModuleGestionnaire(registre, CONNUS);
        ListerLocatairesDuModuleRequete requete = new ListerLocatairesDuModuleRequete("inconnu", new Pagination(1, 10));

        // Act & Assert
        assertThatExceptionOfType(ModuleIntrouvable.class).isThrownBy(() -> liste.traiter(requete))
                .satisfies(erreur -> assertThat(erreur.code()).isEqualTo("locataire.module-introuvable"));
    }

    @Test
    void doitTransmettreLesCriteresDuRegistre() {
        // Arrange
        registre.inscrire("cisss-a", "CISSS A", true, Set.of());
        registre.inscrire("cisss-b", "CISSS B", false, Set.of());
        CriteresRegistre criteres = new CriteresRegistre(Optional.of("cisss"), Optional.of(CriteresRegistre.Statut.SUSPENDU));

        // Act
        Page<LocataireVue> page = new ListerLocatairesGestionnaire(registre).traiter(new ListerLocatairesRequete(new Pagination(1, 10), criteres));

        // Assert
        assertThat(page.elements()).extracting(LocataireVue::code).containsExactly("cisss-b");
    }

    @Test
    void doitIgnorerUneRechercheBlanche() {
        // Act
        CriteresRegistre criteres = new CriteresRegistre(Optional.of("   "), Optional.empty());

        // Assert
        assertThat(criteres).isEqualTo(CriteresRegistre.AUCUN);
    }
}
