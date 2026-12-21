package ca.vinaitsolution.pci.soutien.application;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.doublure.RegistreLocatairesMemoire;
import ca.vinaitsolution.pci.soutien.application.critere.CriteresBillets;
import ca.vinaitsolution.pci.soutien.application.requete.LireBilletDemandeurRequete;
import ca.vinaitsolution.pci.soutien.application.requete.LireBilletPlateformeRequete;
import ca.vinaitsolution.pci.soutien.application.requete.LireCaptureDemandeurRequete;
import ca.vinaitsolution.pci.soutien.application.requete.LireSyntheseBilletsRequete;
import ca.vinaitsolution.pci.soutien.application.requete.ListerBilletsDemandeurRequete;
import ca.vinaitsolution.pci.soutien.application.requete.ListerBilletsPlateformeRequete;
import ca.vinaitsolution.pci.soutien.application.requete.gestionnaire.LireBilletDemandeurGestionnaire;
import ca.vinaitsolution.pci.soutien.application.requete.gestionnaire.LireBilletPlateformeGestionnaire;
import ca.vinaitsolution.pci.soutien.application.requete.gestionnaire.LireCaptureDemandeurGestionnaire;
import ca.vinaitsolution.pci.soutien.application.requete.gestionnaire.LireSyntheseBilletsGestionnaire;
import ca.vinaitsolution.pci.soutien.application.requete.gestionnaire.ListerBilletsDemandeurGestionnaire;
import ca.vinaitsolution.pci.soutien.application.requete.gestionnaire.ListerBilletsPlateformeGestionnaire;
import ca.vinaitsolution.pci.soutien.application.vue.BilletVue;
import ca.vinaitsolution.pci.soutien.application.vue.CaptureVue;
import ca.vinaitsolution.pci.soutien.application.vue.ResumeBilletVue;
import ca.vinaitsolution.pci.soutien.application.vue.SyntheseBilletsVue;
import ca.vinaitsolution.pci.soutien.domaine.entite.Billet;
import ca.vinaitsolution.pci.soutien.domaine.exception.BilletIntrouvable;
import ca.vinaitsolution.pci.soutien.domaine.exception.CaptureAbsente;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Capture;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Priorite;
import ca.vinaitsolution.pci.soutien.domaine.valeur.StatutBillet;
import ca.vinaitsolution.pci.soutien.domaine.valeur.TypeCapture;
import ca.vinaitsolution.pci.soutien.doublure.ChiffrementCaptureFactice;
import ca.vinaitsolution.pci.soutien.doublure.HorlogeSoutien;
import ca.vinaitsolution.pci.soutien.doublure.SoutienFabrique;
import ca.vinaitsolution.pci.soutien.doublure.SoutienMemoire;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Lectures du demandeur et de la console (ST-68, CA-3, CA-4) : retard évalué maintenant, code du tenant, capture déchiffrée. */
class LecturesSoutienTest {

    private static final Instant MAINTENANT = Instant.parse("2026-12-09T15:00:00Z");
    private static final Pagination PREMIERE = new Pagination(1, 20);
    private final HorlogeSoutien horloge = new HorlogeSoutien(MAINTENANT);
    private final SoutienMemoire lectures = new SoutienMemoire();
    private final RegistreLocatairesMemoire registre = new RegistreLocatairesMemoire();
    private final LocataireId hull = registre.inscrire("CISSS-HULL", true);
    private final Acteur demandeur = SoutienFabrique.demandeur();

    @Test
    void doitListerLesBilletsDuDemandeurEnEvaluantLeRetardMaintenant() {
        // Arrange
        lectures.ajouter(SoutienFabrique.billet(hull, demandeur), Optional.empty());

        // Act
        Page<ResumeBilletVue> page = new ListerBilletsDemandeurGestionnaire(lectures, horloge)
                .traiter(new ListerBilletsDemandeurRequete(hull, demandeur, PREMIERE));

        // Assert
        assertThat(page.elements()).singleElement().extracting(ResumeBilletVue::estEnRetard).isEqualTo(true);
    }

    @Test
    void doitTenirPourIntrouvableUnBilletQueLaLectureNeRendPas() {
        // Arrange
        LireBilletDemandeurGestionnaire gestionnaire = new LireBilletDemandeurGestionnaire(lectures, horloge);

        // Act & Assert
        assertThatExceptionOfType(BilletIntrouvable.class).isThrownBy(() -> gestionnaire.traiter(
                new LireBilletDemandeurRequete(hull, demandeur, new BilletId(UUID.randomUUID()))));
    }

    @Test
    void doitRendreLeBilletDuDemandeur() {
        // Arrange
        Billet signale = SoutienFabrique.billet(hull, demandeur);
        lectures.ajouter(signale, Optional.empty());

        // Act
        BilletVue billet = new LireBilletDemandeurGestionnaire(lectures, horloge)
                .traiter(new LireBilletDemandeurRequete(hull, demandeur, signale.id()));

        // Assert
        assertThat(billet.resume().id()).isEqualTo(signale.id().valeur());
        assertThat(billet.resume().locataireCode()).isEmpty();
    }

    @Test
    void doitAjouterLeCodeDuTenantDansLaFileEtGarderLIdentifiantDUnTenantEfface() {
        // Arrange
        UUID efface = UUID.randomUUID();
        lectures.ajouter(SoutienFabrique.billet(hull, demandeur, Priorite.P1, SoutienFabrique.CREE_LE), Optional.empty());
        lectures.ajouter(SoutienFabrique.billet(new LocataireId(efface), demandeur, Priorite.P4, SoutienFabrique.CREE_LE),
                Optional.empty());
        lectures.ajouter(SoutienFabrique.billet(hull, demandeur, Priorite.P4, SoutienFabrique.CREE_LE), Optional.empty());

        // Act
        Page<ResumeBilletVue> page = new ListerBilletsPlateformeGestionnaire(lectures, registre, horloge)
                .traiter(new ListerBilletsPlateformeRequete(CriteresBillets.AUCUN, PREMIERE));

        // Assert
        assertThat(page.elements()).extracting(resume -> resume.locataireCode().orElseThrow())
                .containsExactlyInAnyOrder("CISSS-HULL", efface.toString(), "CISSS-HULL");
    }

    @Test
    void doitAjouterLeCodeDuTenantAuDetailDeLaConsole() {
        // Arrange
        Billet signale = SoutienFabrique.billet(hull, demandeur);
        lectures.ajouter(signale, Optional.empty());

        // Act
        BilletVue billet = new LireBilletPlateformeGestionnaire(lectures, registre, horloge)
                .traiter(new LireBilletPlateformeRequete(signale.id()));

        // Assert
        assertThat(billet.resume().locataireCode()).contains("CISSS-HULL");
        assertThat(billet.toString()).doesNotContain("filtre");
    }

    @Test
    void doitTenirPourIntrouvableUnBilletAbsentDeLaFile() {
        // Arrange
        LireBilletPlateformeGestionnaire gestionnaire = new LireBilletPlateformeGestionnaire(lectures, registre, horloge);

        // Act & Assert
        assertThatExceptionOfType(BilletIntrouvable.class)
                .isThrownBy(() -> gestionnaire.traiter(new LireBilletPlateformeRequete(new BilletId(UUID.randomUUID()))));
    }

    @Test
    void doitLireLaSyntheseMaintenant() {
        // Arrange
        lectures.ajouter(SoutienFabrique.billet(hull, demandeur, Priorite.P1, SoutienFabrique.CREE_LE), Optional.empty());

        // Act
        SyntheseBilletsVue synthese = new LireSyntheseBilletsGestionnaire(lectures, horloge).traiter(new LireSyntheseBilletsRequete());

        // Assert
        assertThat(synthese.ouvertsParPriorite()).containsEntry("P1", 1L).containsEntry("P4", 0L);
        assertThat(synthese.enRetard()).isOne();
    }

    @Test
    void doitRendreSaCaptureDechiffreeAuDemandeur() {
        // Arrange
        SoutienMemoire memoire = new SoutienMemoire();
        ChiffrementCaptureFactice chiffrement = new ChiffrementCaptureFactice();
        Billet billet = SoutienFabrique.billet(hull, demandeur);
        memoire.ajouter(billet, Optional.of(chiffrement.chiffrer(hull, billet.id(), new Capture(SoutienFabrique.JPEG, TypeCapture.JPEG))));

        // Act
        CaptureVue capture = new LireCaptureDemandeurGestionnaire(memoire, chiffrement)
                .traiter(new LireCaptureDemandeurRequete(hull, demandeur, billet.id()));

        // Assert
        assertThat(capture).isEqualTo(new CaptureVue(SoutienFabrique.JPEG, "image/jpeg"))
                .hasSameHashCodeAs(new CaptureVue(SoutienFabrique.JPEG, "image/jpeg"))
                .isNotEqualTo(new CaptureVue(SoutienFabrique.JPEG, "image/png")).isNotEqualTo("autre");
        assertThat(capture.toString()).isEqualTo("CaptureVue[image/jpeg]");
    }

    @Test
    void doitSignalerAuDemandeurUneCaptureAbsente() {
        // Arrange
        LireCaptureDemandeurGestionnaire gestionnaire = new LireCaptureDemandeurGestionnaire(new SoutienMemoire(),
                new ChiffrementCaptureFactice());

        // Act & Assert
        assertThatExceptionOfType(CaptureAbsente.class).isThrownBy(() -> gestionnaire.traiter(
                new LireCaptureDemandeurRequete(hull, demandeur, new BilletId(UUID.randomUUID()))));
    }

    @Test
    void doitTraduireLesFiltresTextuelsDeLaFile() {
        // Act
        CriteresBillets criteres = CriteresBillets.depuis(Optional.of("P2"), Optional.of("EN_ATTENTE_DEMANDEUR"), true);

        // Assert
        assertThat(criteres).isEqualTo(new CriteresBillets(Optional.of(Priorite.P2), Optional.of(StatutBillet.EN_ATTENTE_DEMANDEUR),
                true));
        assertThat(CriteresBillets.depuis(Optional.of(" "), Optional.empty(), false)).isEqualTo(CriteresBillets.AUCUN);
        assertThat(CriteresBillets.depuis(Optional.empty(), Optional.of(" "), false)).isEqualTo(CriteresBillets.AUCUN);
    }

    @Test
    void doitRefuserUnePrioriteInconnueEnFiltre() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> CriteresBillets.depuis(Optional.of("P0"), Optional.empty(), false));
    }

    @Test
    void doitRefuserUnStatutInconnuEnFiltre() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> CriteresBillets.depuis(Optional.empty(), Optional.of("OUVERT"), false));
    }
}
