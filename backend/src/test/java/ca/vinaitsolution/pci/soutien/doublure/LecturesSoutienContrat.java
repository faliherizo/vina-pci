package ca.vinaitsolution.pci.soutien.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.soutien.application.critere.CriteresBillets;
import ca.vinaitsolution.pci.soutien.application.port.BilletsDemandeurLecture;
import ca.vinaitsolution.pci.soutien.application.port.BilletsPlateforme;
import ca.vinaitsolution.pci.soutien.application.port.BilletsPlateformeLecture;
import ca.vinaitsolution.pci.soutien.application.port.CapturesPlateforme;
import ca.vinaitsolution.pci.soutien.application.vue.BilletVue;
import ca.vinaitsolution.pci.soutien.application.vue.ResumeBilletVue;
import ca.vinaitsolution.pci.soutien.application.vue.SyntheseBilletsVue;
import ca.vinaitsolution.pci.soutien.domaine.entite.Billet;
import ca.vinaitsolution.pci.soutien.domaine.port.BilletRepository;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Auteur;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.CaptureChiffree;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Priorite;
import ca.vinaitsolution.pci.soutien.domaine.valeur.StatutBillet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.TypeCapture;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static ca.vinaitsolution.pci.soutien.doublure.SoutienFabrique.CREE_LE;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contrat des ports de lecture du soutien (demandeur et console), exécuté contre la doublure et contre Spring Data JPA (LSP) :
 * filtre par demandeur, tri, filtres de la file, synthèse, fil et consultations du détail. Données partagées : chaque test
 * compare des écarts ou marque ses billets.
 */
public interface LecturesSoutienContrat {

    Pagination PREMIERE = new Pagination(1, 100);

    BilletRepository billets();

    BilletsPlateforme plateforme();

    CapturesPlateforme capturesPlateforme();

    BilletsDemandeurLecture lectureDemandeur();

    BilletsPlateformeLecture lecturePlateforme();

    @Test
    default void doitListerLesSeulsBilletsDuDemandeurLesPlusRecentsDAbord() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Acteur demandeur = SoutienFabrique.demandeur();
        Billet ancien = SoutienFabrique.billet(locataire, demandeur, Priorite.P3, CREE_LE);
        Billet recent = SoutienFabrique.billet(locataire, demandeur, Priorite.P1, CREE_LE.plusSeconds(60));
        billets().ajouter(ancien, Optional.empty());
        billets().ajouter(recent, Optional.empty());
        billets().ajouter(SoutienFabrique.billet(locataire, SoutienFabrique.demandeur()), Optional.empty());

        // Act
        Page<ResumeBilletVue> page = lectureDemandeur().lister(locataire, demandeur, PREMIERE, CREE_LE);

        // Assert
        assertThat(page.elements()).extracting(ResumeBilletVue::id).containsExactly(recent.id().valeur(), ancien.id().valeur());
        assertThat(page.total()).isEqualTo(2);
    }

    @Test
    default void doitRendreLeDetailAvecLeFilEtLesConsultationsDeLaCapture() {
        // Arrange
        Acteur demandeur = SoutienFabrique.demandeur();
        Billet billet = SoutienFabrique.billet(new LocataireId(UUID.randomUUID()), demandeur);
        billets().ajouter(billet, Optional.of(new CaptureChiffree(SoutienFabrique.PNG, TypeCapture.PNG)));
        plateforme().enregistrer(billet.repondreEditeur(SoutienFabrique.message(Auteur.EDITEUR, CREE_LE.plusSeconds(30)), true));
        capturesPlateforme().consulter(billet.id(), new Acteur("operateur-test"), CREE_LE.plusSeconds(40));

        // Act
        Optional<BilletVue> detail = lectureDemandeur().lire(billet.signalement().locataire(), demandeur, billet.id(), CREE_LE);

        // Assert
        assertThat(detail).get().satisfies(vue -> {
            assertThat(vue.resume().statut()).isEqualTo("EN_ATTENTE_DEMANDEUR");
            assertThat(vue.messages()).extracting(message -> message.auteur()).containsExactly("EDITEUR");
            assertThat(vue.consultationsCapture()).containsExactly(CREE_LE.plusSeconds(40));
            assertThat(vue.echeances().prisEnChargeLe()).contains(CREE_LE.plusSeconds(30));
        });
        assertThat(lectureDemandeur().lire(billet.signalement().locataire(), SoutienFabrique.demandeur(), billet.id(), CREE_LE))
                .isEmpty();
    }

    @Test
    default void doitFiltrerLaFileEtLaTrierParEcheanceCourante() {
        // Arrange
        String marque = UUID.randomUUID().toString();
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Billet tardif = SoutienFabrique.billet(locataire, new Acteur(marque), Priorite.P4, CREE_LE.minus(Duration.ofDays(30)));
        Billet proche = SoutienFabrique.billet(locataire, new Acteur(marque), Priorite.P4, CREE_LE.minus(Duration.ofDays(60)));
        billets().ajouter(tardif, Optional.empty());
        billets().ajouter(proche, Optional.empty());
        billets().ajouter(SoutienFabrique.billet(locataire, new Acteur(marque), Priorite.P4, CREE_LE).fermer(CREE_LE), Optional.empty());

        // Act
        Page<ResumeBilletVue> file = lecturePlateforme().lister(new CriteresBillets(Optional.of(Priorite.P4),
                Optional.of(StatutBillet.NOUVEAU), true), PREMIERE, CREE_LE);

        // Assert
        assertThat(file.elements()).extracting(ResumeBilletVue::id).containsSubsequence(proche.id().valeur(), tardif.id().valeur());
        assertThat(file.elements()).allSatisfy(resume -> {
            assertThat(resume.priorite()).isEqualTo("P4");
            assertThat(resume.statut()).isEqualTo("NOUVEAU");
        });
    }

    @Test
    default void doitCompterLesOuvertsParPrioriteEtLesRetards() {
        // Arrange
        Instant loin = Instant.parse("2099-01-01T00:00:00Z");
        SyntheseBilletsVue avant = lecturePlateforme().synthese(loin);
        billets().ajouter(SoutienFabrique.billet(new LocataireId(UUID.randomUUID()), SoutienFabrique.demandeur(), Priorite.P1, CREE_LE),
                Optional.empty());

        // Act
        SyntheseBilletsVue apres = lecturePlateforme().synthese(loin);

        // Assert
        assertThat(apres.ouvertsParPriorite()).containsOnlyKeys("P1", "P2", "P3", "P4");
        assertThat(apres.ouvertsParPriorite().get("P1")).isEqualTo(avant.ouvertsParPriorite().get("P1") + 1);
        assertThat(apres.enRetard()).isEqualTo(avant.enRetard() + 1);
    }

    @Test
    default void doitLireUnBilletDeLaFileOuRienSIlEstAbsent() {
        // Arrange
        Billet billet = SoutienFabrique.billet(new LocataireId(UUID.randomUUID()), SoutienFabrique.demandeur());
        billets().ajouter(billet, Optional.empty());

        // Act
        Optional<BilletVue> lu = lecturePlateforme().lire(billet.id(), CREE_LE);

        // Assert
        assertThat(lu).get().extracting(vue -> vue.resume().locataireId()).isEqualTo(billet.signalement().locataire().valeur());
        assertThat(lecturePlateforme().lire(new BilletId(UUID.randomUUID()), CREE_LE))
                .isEmpty();
    }
}
