package ca.vinaitsolution.pci.soutien.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.soutien.application.port.BilletsPlateforme;
import ca.vinaitsolution.pci.soutien.application.port.CapturesLecture;
import ca.vinaitsolution.pci.soutien.application.port.CapturesPlateforme;
import ca.vinaitsolution.pci.soutien.application.vue.CaptureStockeeVue;
import ca.vinaitsolution.pci.soutien.domaine.entite.Billet;
import ca.vinaitsolution.pci.soutien.domaine.exception.BilletIntrouvable;
import ca.vinaitsolution.pci.soutien.domaine.port.BilletRepository;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Auteur;
import ca.vinaitsolution.pci.soutien.domaine.valeur.CaptureChiffree;
import ca.vinaitsolution.pci.soutien.domaine.valeur.TypeCapture;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

import static ca.vinaitsolution.pci.soutien.doublure.SoutienFabrique.CREE_LE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Contrat des ports d'écriture et de capture du soutien, exécuté contre la doublure et contre Spring Data JPA (LSP, ADR 0009). */
public interface BilletRepositoryContrat {

    BilletRepository billets();

    BilletsPlateforme plateforme();

    CapturesLecture capturesDemandeur();

    CapturesPlateforme capturesPlateforme();

    @Test
    default void doitRelireUnBilletDansSonTenantSeulement() {
        // Arrange
        Billet billet = SoutienFabrique.billet(new LocataireId(UUID.randomUUID()), SoutienFabrique.demandeur());

        // Act
        billets().ajouter(billet, Optional.empty());

        // Assert
        assertThat(billets().charger(billet.signalement().locataire(), billet.id())).contains(billet);
        assertThat(billets().charger(new LocataireId(UUID.randomUUID()), billet.id())).isEmpty();
        assertThat(plateforme().charger(billet.id())).contains(billet);
    }

    @Test
    default void doitAjouterLesNouveauxMessagesEtLeSuiviSansToucherAuxAnciens() {
        // Arrange
        Billet billet = SoutienFabrique.billet(new LocataireId(UUID.randomUUID()), SoutienFabrique.demandeur());
        billets().ajouter(billet, Optional.empty());
        Billet repondu = billet.repondreEditeur(SoutienFabrique.message(Auteur.EDITEUR, CREE_LE.plus(Duration.ofMinutes(5))), true);
        plateforme().enregistrer(repondu);
        Billet relance = repondu.repondreDemandeur(SoutienFabrique.message(Auteur.DEMANDEUR, CREE_LE.plus(Duration.ofMinutes(9))));

        // Act
        billets().enregistrer(relance);

        // Assert
        assertThat(plateforme().charger(billet.id())).contains(relance);
    }

    @Test
    default void doitRefuserDEnregistrerUnBilletAbsent() {
        // Arrange
        Billet absent = SoutienFabrique.billet(new LocataireId(UUID.randomUUID()), SoutienFabrique.demandeur());

        // Act & Assert
        assertThatExceptionOfType(BilletIntrouvable.class).isThrownBy(() -> plateforme().enregistrer(absent));
    }

    @Test
    default void doitRendreLaCaptureASonDemandeurSeulement() {
        // Arrange
        Acteur demandeur = SoutienFabrique.demandeur();
        Billet billet = SoutienFabrique.billet(new LocataireId(UUID.randomUUID()), demandeur);
        billets().ajouter(billet, Optional.of(new CaptureChiffree(SoutienFabrique.PNG, TypeCapture.PNG)));
        LocataireId locataire = billet.signalement().locataire();

        // Act
        Optional<CaptureStockeeVue> lue = capturesDemandeur().duDemandeur(locataire, demandeur, billet.id());

        // Assert
        assertThat(lue).get().satisfies(capture -> {
            assertThat(capture.locataire()).isEqualTo(locataire);
            assertThat(capture.capture().contenu()).isEqualTo(SoutienFabrique.PNG);
        });
        assertThat(capturesDemandeur().duDemandeur(locataire, SoutienFabrique.demandeur(), billet.id())).isEmpty();
    }

    @Test
    default void doitRendreLaCaptureALEditeurAvecLeTenantPourLaDechiffrer() {
        // Arrange
        Billet billet = SoutienFabrique.billet(new LocataireId(UUID.randomUUID()), SoutienFabrique.demandeur());
        billets().ajouter(billet, Optional.of(new CaptureChiffree(SoutienFabrique.JPEG, TypeCapture.JPEG)));

        // Act
        Optional<CaptureStockeeVue> lue = capturesPlateforme().consulter(billet.id(), new Acteur("operateur-test"), CREE_LE);

        // Assert
        assertThat(lue).get().extracting(CaptureStockeeVue::locataire).isEqualTo(billet.signalement().locataire());
        assertThat(lue.orElseThrow().capture().type()).isEqualTo(TypeCapture.JPEG);
    }

    @Test
    default void doitNeRienRendrePourUnBilletSansCapture() {
        // Arrange
        Billet billet = SoutienFabrique.billet(new LocataireId(UUID.randomUUID()), SoutienFabrique.demandeur());
        billets().ajouter(billet, Optional.empty());

        // Act
        Optional<CaptureStockeeVue> lue = capturesPlateforme().consulter(billet.id(), new Acteur("operateur-test"), CREE_LE);

        // Assert
        assertThat(lue).isEmpty();
        assertThat(capturesDemandeur().duDemandeur(billet.signalement().locataire(), billet.signalement().demandeur(),
                billet.id())).isEmpty();
    }
}
