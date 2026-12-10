package ca.vinaitsolution.pci.soutien.application;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.soutien.application.commande.ChangerStatutBilletCommande;
import ca.vinaitsolution.pci.soutien.application.commande.ConsulterCaptureCommande;
import ca.vinaitsolution.pci.soutien.application.commande.ReclasserBilletCommande;
import ca.vinaitsolution.pci.soutien.application.commande.RepondreDemandeurCommande;
import ca.vinaitsolution.pci.soutien.application.commande.RepondreEditeurCommande;
import ca.vinaitsolution.pci.soutien.application.commande.gestionnaire.ChangerStatutBilletGestionnaire;
import ca.vinaitsolution.pci.soutien.application.commande.gestionnaire.ConsulterCaptureGestionnaire;
import ca.vinaitsolution.pci.soutien.application.commande.gestionnaire.OutilsSoutienGestionnaire;
import ca.vinaitsolution.pci.soutien.application.commande.gestionnaire.ReclasserBilletGestionnaire;
import ca.vinaitsolution.pci.soutien.application.commande.gestionnaire.RepondreDemandeurGestionnaire;
import ca.vinaitsolution.pci.soutien.application.commande.gestionnaire.RepondreEditeurGestionnaire;
import ca.vinaitsolution.pci.soutien.application.vue.CaptureVue;
import ca.vinaitsolution.pci.soutien.domaine.entite.Billet;
import ca.vinaitsolution.pci.soutien.domaine.exception.BilletIntrouvable;
import ca.vinaitsolution.pci.soutien.domaine.exception.CaptureAbsente;
import ca.vinaitsolution.pci.soutien.domaine.service.CalculEcheances;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Auteur;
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

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

import static ca.vinaitsolution.pci.soutien.doublure.SoutienFabrique.CREE_LE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Réponses, reclassement, résolution et consultation consignée de la capture (ST-68, CA-3, CA-5, ADR 0060). */
class TraitementBilletTest {

    private static final Instant MAINTENANT = CREE_LE.plus(Duration.ofHours(2));
    private final SoutienMemoire memoire = new SoutienMemoire();
    private final ChiffrementCaptureFactice chiffrement = new ChiffrementCaptureFactice();
    private final OutilsSoutienGestionnaire outils = new OutilsSoutienGestionnaire(new HorlogeSoutien(MAINTENANT), UUID::randomUUID,
            new CalculEcheances(ZoneId.of("America/Toronto")));
    private final Acteur demandeur = SoutienFabrique.demandeur();
    private final Billet billet = SoutienFabrique.billet(new LocataireId(UUID.randomUUID()), demandeur);
    private final LocataireId locataire = billet.signalement().locataire();

    @Test
    void doitPrendreEnChargeEtAttendreLeDemandeurALaReponseDeLEditeur() {
        // Arrange
        memoire.ajouter(billet, Optional.empty());

        // Act
        new RepondreEditeurGestionnaire(memoire, outils).traiter(new RepondreEditeurCommande(billet.id(), "Pouvez-vous préciser ?", true));

        // Assert
        Billet repondu = memoire.charger(billet.id()).orElseThrow();
        assertThat(repondu.suivi().statut()).isEqualTo(StatutBillet.EN_ATTENTE_DEMANDEUR);
        assertThat(repondu.suivi().jalons().prisEnChargeLe()).contains(MAINTENANT);
        assertThat(repondu.messages()).singleElement().satisfies(message -> {
            assertThat(message.auteur()).isEqualTo(Auteur.EDITEUR);
            assertThat(message.envoyeLe()).isEqualTo(MAINTENANT);
        });
    }

    @Test
    void doitAjouterLaReponseDuDemandeurASonPropreBillet() {
        // Arrange
        memoire.ajouter(billet.repondreEditeur(SoutienFabrique.message(Auteur.EDITEUR, CREE_LE), true), Optional.empty());

        // Act
        new RepondreDemandeurGestionnaire(memoire, outils).traiter(new RepondreDemandeurCommande(locataire, demandeur, billet.id(),
                "Oui, sur l'unité 3B."));

        // Assert
        assertThat(memoire.charger(billet.id()).orElseThrow().suivi().statut()).isEqualTo(StatutBillet.PRIS_EN_CHARGE);
    }

    @Test
    void doitTenirPourIntrouvableLeBilletDUneAutrePersonne() {
        // Arrange
        memoire.ajouter(billet, Optional.empty());
        RepondreDemandeurGestionnaire gestionnaire = new RepondreDemandeurGestionnaire(memoire, outils);

        // Act & Assert
        assertThatExceptionOfType(BilletIntrouvable.class).isThrownBy(() -> gestionnaire.traiter(new RepondreDemandeurCommande(
                locataire, SoutienFabrique.demandeur(), billet.id(), "Intrusion")));
    }

    @Test
    void doitTenirPourIntrouvableLeBilletDUnAutreTenant() {
        // Arrange
        memoire.ajouter(billet, Optional.empty());
        RepondreDemandeurGestionnaire gestionnaire = new RepondreDemandeurGestionnaire(memoire, outils);

        // Act & Assert
        assertThatExceptionOfType(BilletIntrouvable.class).isThrownBy(() -> gestionnaire.traiter(new RepondreDemandeurCommande(
                new LocataireId(UUID.randomUUID()), demandeur, billet.id(), "Intrusion")));
    }

    @Test
    void doitReclasserDepuisLaCreationDuBillet() {
        // Arrange
        memoire.ajouter(billet, Optional.empty());

        // Act
        new ReclasserBilletGestionnaire(memoire, outils).traiter(new ReclasserBilletCommande(billet.id(), "P1"));

        // Assert
        Billet reclasse = memoire.charger(billet.id()).orElseThrow();
        assertThat(reclasse.suivi().priorite()).isEqualTo(Priorite.P1);
        assertThat(reclasse.suivi().echeances().priseEnCharge()).isEqualTo(CREE_LE.plus(Duration.ofHours(4)));
    }

    @Test
    void doitRefuserUnePrioriteInconnueAvantToutChargement() {
        // Arrange
        ReclasserBilletGestionnaire gestionnaire = new ReclasserBilletGestionnaire(memoire, outils);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> gestionnaire.traiter(new ReclasserBilletCommande(new BilletId(UUID.randomUUID()), "URGENT")))
                .satisfies(erreur -> assertThat(erreur.erreurs()).containsExactly(new ErreurChamp("priorite", "soutien.priorite-invalide")));
    }

    @Test
    void doitResoudrePuisFermer() {
        // Arrange
        memoire.ajouter(billet, Optional.empty());
        ChangerStatutBilletGestionnaire gestionnaire = new ChangerStatutBilletGestionnaire(memoire, outils);
        gestionnaire.traiter(new ChangerStatutBilletCommande(billet.id(), "RESOLU"));

        // Act
        gestionnaire.traiter(new ChangerStatutBilletCommande(billet.id(), "FERME"));

        // Assert
        Billet ferme = memoire.charger(billet.id()).orElseThrow();
        assertThat(ferme.suivi().statut()).isEqualTo(StatutBillet.FERME);
        assertThat(ferme.suivi().jalons().resoluLe()).contains(MAINTENANT);
    }

    @Test
    void doitRefuserUnStatutQuiNEstNiResoluNiFerme() {
        // Arrange
        ChangerStatutBilletGestionnaire gestionnaire = new ChangerStatutBilletGestionnaire(memoire, outils);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> gestionnaire.traiter(new ChangerStatutBilletCommande(billet.id(), "NOUVEAU")))
                .satisfies(erreur -> assertThat(erreur.erreurs()).containsExactly(new ErreurChamp("statut", "soutien.statut-invalide")));
    }

    @Test
    void doitTenirPourIntrouvableUnBilletAbsentALaReponseDeLEditeur() {
        // Arrange
        RepondreEditeurGestionnaire gestionnaire = new RepondreEditeurGestionnaire(memoire, outils);

        // Act & Assert
        assertThatExceptionOfType(BilletIntrouvable.class)
                .isThrownBy(() -> gestionnaire.traiter(new RepondreEditeurCommande(new BilletId(UUID.randomUUID()), "Bonjour", false)));
    }

    @Test
    void doitTenirPourIntrouvableUnBilletAbsentAuReclassement() {
        // Arrange
        ReclasserBilletGestionnaire gestionnaire = new ReclasserBilletGestionnaire(memoire, outils);

        // Act & Assert
        assertThatExceptionOfType(BilletIntrouvable.class)
                .isThrownBy(() -> gestionnaire.traiter(new ReclasserBilletCommande(new BilletId(UUID.randomUUID()), "P2")));
    }

    @Test
    void doitTenirPourIntrouvableUnBilletAbsentALaFermeture() {
        // Arrange
        ChangerStatutBilletGestionnaire gestionnaire = new ChangerStatutBilletGestionnaire(memoire, outils);

        // Act & Assert
        assertThatExceptionOfType(BilletIntrouvable.class)
                .isThrownBy(() -> gestionnaire.traiter(new ChangerStatutBilletCommande(new BilletId(UUID.randomUUID()), "FERME")));
    }

    @Test
    void doitDechiffrerLaCaptureEtConsignerSaConsultation() {
        // Arrange
        memoire.ajouter(billet, Optional.of(chiffrement.chiffrer(locataire, billet.id(),
                new Capture(SoutienFabrique.PNG, TypeCapture.PNG))));
        Acteur operateur = new Acteur("operateur-test");

        // Act
        CaptureVue capture = new ConsulterCaptureGestionnaire(memoire, chiffrement, outils)
                .traiter(new ConsulterCaptureCommande(billet.id(), operateur));

        // Assert
        assertThat(capture.octets()).isEqualTo(SoutienFabrique.PNG);
        assertThat(capture.media()).isEqualTo("image/png");
        assertThat(memoire.consultations()).containsExactly(new SoutienMemoire.Consultation(billet.id(), operateur, MAINTENANT));
    }

    @Test
    void doitSignalerUneCaptureAbsente() {
        // Arrange
        memoire.ajouter(billet, Optional.empty());
        ConsulterCaptureGestionnaire gestionnaire = new ConsulterCaptureGestionnaire(memoire, chiffrement, outils);

        // Act & Assert
        assertThatExceptionOfType(CaptureAbsente.class)
                .isThrownBy(() -> gestionnaire.traiter(new ConsulterCaptureCommande(billet.id(), new Acteur("operateur-test"))));
    }
}
