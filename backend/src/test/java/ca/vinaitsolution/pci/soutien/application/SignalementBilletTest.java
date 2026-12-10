package ca.vinaitsolution.pci.soutien.application;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.soutien.application.commande.SignalerBilletCommande;
import ca.vinaitsolution.pci.soutien.application.commande.gestionnaire.OutilsSoutienGestionnaire;
import ca.vinaitsolution.pci.soutien.application.commande.gestionnaire.SignalerBilletGestionnaire;
import ca.vinaitsolution.pci.soutien.application.validator.SaisieBilletValidator;
import ca.vinaitsolution.pci.soutien.domaine.entite.Billet;
import ca.vinaitsolution.pci.soutien.domaine.service.CalculEcheances;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Priorite;
import ca.vinaitsolution.pci.soutien.domaine.valeur.StatutBillet;
import ca.vinaitsolution.pci.soutien.doublure.ChiffrementCaptureFactice;
import ca.vinaitsolution.pci.soutien.doublure.HorlogeSoutien;
import ca.vinaitsolution.pci.soutien.doublure.SoutienFabrique;
import ca.vinaitsolution.pci.soutien.doublure.SoutienMemoire;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

import static ca.vinaitsolution.pci.soutien.doublure.SoutienFabrique.CREE_LE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Signalement d'un problème (ST-68, CA-1, CA-2) : validation complète, échéances de l'annexe 5, capture chiffrée. */
class SignalementBilletTest {

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final Acteur demandeur = SoutienFabrique.demandeur();
    private final SoutienMemoire memoire = new SoutienMemoire();
    private final SignalerBilletGestionnaire gestionnaire = new SignalerBilletGestionnaire(new SaisieBilletValidator(), memoire,
            new ChiffrementCaptureFactice(), new OutilsSoutienGestionnaire(new HorlogeSoutien(CREE_LE), UUID::randomUUID,
            new CalculEcheances(ZoneId.of("America/Toronto"))));

    @Test
    void doitOuvrirUnBilletP1AvecSesEcheancesSansCapture() {
        // Arrange
        SignalerBilletCommande commande = commande(saisie("P1", Optional.empty(), true, false));

        // Act
        BilletId id = gestionnaire.traiter(commande);

        // Assert
        Billet billet = memoire.charger(locataire, id).orElseThrow();
        assertThat(billet.suivi().statut()).isEqualTo(StatutBillet.NOUVEAU);
        assertThat(billet.suivi().priorite()).isEqualTo(Priorite.P1);
        assertThat(billet.suivi().echeances().priseEnCharge()).isEqualTo(Instant.parse("2026-12-08T19:00:00Z"));
        assertThat(billet.signalement().demandeur()).isEqualTo(demandeur);
        assertThat(billet.signalement().contenu().aCapture()).isFalse();
    }

    @Test
    void doitChiffrerLaCaptureAttestee() {
        // Arrange
        SignalerBilletCommande commande = commande(saisie("P3", Optional.of(
                new SignalerBilletCommande.CaptureSaisie(SoutienFabrique.PNG, "image/png")), true, true));

        // Act
        BilletId id = gestionnaire.traiter(commande);

        // Assert
        assertThat(memoire.charger(locataire, id).orElseThrow().signalement().contenu().aCapture()).isTrue();
        assertThat(memoire.duDemandeur(locataire, demandeur, id).orElseThrow().capture().contenu())
                .isNotEqualTo(SoutienFabrique.PNG);
    }

    @Test
    void doitRapporterToutesLesErreursEnsembleChacuneSurSonChamp() {
        // Arrange
        SignalerBilletCommande.Saisie saisie = new SignalerBilletCommande.Saisie("", null, "P9", "cas", Optional.of(
                new SignalerBilletCommande.CaptureSaisie(SoutienFabrique.PNG, "image/gif")), false, false);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> gestionnaire.traiter(commande(saisie)))
                .satisfies(erreur -> assertThat(erreur.erreurs()).containsExactlyInAnyOrder(
                        new ErreurChamp("titre", "soutien.titre-requis"),
                        new ErreurChamp("description", "soutien.description-requise"),
                        new ErreurChamp("ecran", "soutien.ecran-invalide"),
                        new ErreurChamp("priorite", "soutien.priorite-invalide"),
                        new ErreurChamp("capture", "soutien.capture-invalide"),
                        new ErreurChamp("consentementEnvoi", "soutien.consentement-requis"),
                        new ErreurChamp("attestationCapture", "soutien.attestation-capture-requise")));
    }

    @Test
    void doitNExigerLAttestationQueSIlYAUneCapture() {
        // Arrange
        SignalerBilletCommande commande = commande(saisie("P4", Optional.empty(), true, false));

        // Act
        BilletId id = gestionnaire.traiter(commande);

        // Assert
        assertThat(memoire.charger(locataire, id)).isPresent();
        assertThat(commande.saisie().toString()).isEqualTo("Saisie[P4]");
        assertThat(new SignalerBilletCommande.CaptureSaisie(SoutienFabrique.PNG, null).toString()).isEqualTo("CaptureSaisie[]");
    }

    private SignalerBilletCommande commande(SignalerBilletCommande.Saisie saisie) {
        return new SignalerBilletCommande(locataire, demandeur, saisie);
    }

    private static SignalerBilletCommande.Saisie saisie(String priorite, Optional<SignalerBilletCommande.CaptureSaisie> capture,
                                                        boolean consentement, boolean attestation) {
        return new SignalerBilletCommande.Saisie("Liste des cas vide", "Page blanche après le filtre.", priorite,
                "/surveillance/cas", capture, consentement, attestation);
    }
}
