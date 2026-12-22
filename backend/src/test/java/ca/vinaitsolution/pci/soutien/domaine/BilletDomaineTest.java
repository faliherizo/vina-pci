package ca.vinaitsolution.pci.soutien.domaine;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.soutien.domaine.entite.Billet;
import ca.vinaitsolution.pci.soutien.domaine.exception.BilletFerme;
import ca.vinaitsolution.pci.soutien.domaine.exception.FilComplet;
import ca.vinaitsolution.pci.soutien.domaine.exception.TransitionInvalide;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Auteur;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Echeances;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Priorite;
import ca.vinaitsolution.pci.soutien.domaine.valeur.StatutBillet;
import ca.vinaitsolution.pci.soutien.doublure.SoutienFabrique;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.stream.Stream;

import static ca.vinaitsolution.pci.soutien.doublure.SoutienFabrique.CREE_LE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/** Cycle de vie d'un billet (ST-68, CA-3, CA-5) : réponses, attente, reprise, reclassement, résolution, fermeture. */
class BilletDomaineTest {

    private static final Instant PLUS_TARD = CREE_LE.plus(Duration.ofHours(1));
    private final Billet nouveau = SoutienFabrique.billet(new LocataireId(UUID.randomUUID()), SoutienFabrique.demandeur());

    @Test
    void doitOuvrirUnBilletNouveauSansMessageNiJalon() {
        // Act
        StatutBillet statut = nouveau.suivi().statut();

        // Assert
        assertThat(statut).isEqualTo(StatutBillet.NOUVEAU);
        assertThat(nouveau.messages()).isEmpty();
        assertThat(nouveau.suivi().jalons().prisEnChargeLe()).isEmpty();
    }

    @Test
    void doitPrendreEnChargeALaPremiereReponseDeLEditeurEtAttendreLeDemandeur() {
        // Act
        Billet repondu = nouveau.repondreEditeur(SoutienFabrique.message(Auteur.EDITEUR, PLUS_TARD), true);

        // Assert
        assertThat(repondu.suivi().statut()).isEqualTo(StatutBillet.EN_ATTENTE_DEMANDEUR);
        assertThat(repondu.suivi().jalons().prisEnChargeLe()).contains(PLUS_TARD);
        assertThat(repondu.messages()).hasSize(1);
    }

    @Test
    void doitGarderLaPremierePriseEnChargeAuxReponsesSuivantes() {
        // Arrange
        Billet repondu = nouveau.repondreEditeur(SoutienFabrique.message(Auteur.EDITEUR, PLUS_TARD), true);

        // Act
        Billet relance = repondu.repondreEditeur(SoutienFabrique.message(Auteur.EDITEUR, PLUS_TARD.plusSeconds(60)), false);

        // Assert
        assertThat(relance.suivi().statut()).isEqualTo(StatutBillet.PRIS_EN_CHARGE);
        assertThat(relance.suivi().jalons().prisEnChargeLe()).contains(PLUS_TARD);
    }

    @Test
    void doitReprendreUnBilletEnAttenteQuandLeDemandeurRepond() {
        // Arrange
        Billet enAttente = nouveau.repondreEditeur(SoutienFabrique.message(Auteur.EDITEUR, PLUS_TARD), true);

        // Act
        Billet repris = enAttente.repondreDemandeur(SoutienFabrique.message(Auteur.DEMANDEUR, PLUS_TARD.plusSeconds(60)));

        // Assert
        assertThat(repris.suivi().statut()).isEqualTo(StatutBillet.PRIS_EN_CHARGE);
        assertThat(repris.messages()).extracting(message -> message.auteur()).containsExactly(Auteur.EDITEUR, Auteur.DEMANDEUR);
    }

    @Test
    void doitRouvrirUnBilletResoluQuandLeDemandeurRepond() {
        // Arrange
        Billet resolu = nouveau.resoudre(PLUS_TARD);

        // Act
        Billet rouvert = resolu.repondreDemandeur(SoutienFabrique.message(Auteur.DEMANDEUR, PLUS_TARD.plusSeconds(60)));

        // Assert
        assertThat(rouvert.suivi().statut()).isEqualTo(StatutBillet.PRIS_EN_CHARGE);
        assertThat(rouvert.suivi().jalons().resoluLe()).isEmpty();
        assertThat(rouvert.suivi().jalons().prisEnChargeLe()).contains(PLUS_TARD);
    }

    @Test
    void doitLaisserUnBilletNouveauNouveauQuandLeDemandeurPrecise() {
        // Act
        Billet precise = nouveau.repondreDemandeur(SoutienFabrique.message(Auteur.DEMANDEUR, PLUS_TARD));

        // Assert
        assertThat(precise.suivi().statut()).isEqualTo(StatutBillet.NOUVEAU);
        assertThat(precise.messages()).hasSize(1);
    }

    @Test
    void doitRefuserUnMessageDontLAuteurNeCorrespondPas() {
        // Act & Assert
        assertThatIllegalArgumentException()
                .isThrownBy(() -> nouveau.repondreDemandeur(SoutienFabrique.message(Auteur.EDITEUR, PLUS_TARD)));
    }

    @Test
    void doitReclasserAvecDeNouvellesEcheancesSansChangerLeStatut() {
        // Arrange
        Echeances echeances = new Echeances(CREE_LE.plusSeconds(10), CREE_LE.plusSeconds(20));

        // Act
        Billet reclasse = nouveau.reclasser(Priorite.P1, echeances);

        // Assert
        assertThat(reclasse.suivi().priorite()).isEqualTo(Priorite.P1);
        assertThat(reclasse.suivi().echeances()).isEqualTo(echeances);
        assertThat(reclasse.suivi().statut()).isEqualTo(StatutBillet.NOUVEAU);
    }

    @Test
    void doitResoudreUnBilletOuvertEnPosantLesDeuxJalons() {
        // Act
        Billet resolu = nouveau.resoudre(PLUS_TARD);

        // Assert
        assertThat(resolu.suivi().statut()).isEqualTo(StatutBillet.RESOLU);
        assertThat(resolu.suivi().jalons().resoluLe()).contains(PLUS_TARD);
        assertThat(resolu.suivi().jalons().prisEnChargeLe()).contains(PLUS_TARD);
    }

    @Test
    void doitRefuserDeResoudreUnBilletDejaResolu() {
        // Arrange
        Billet resolu = nouveau.resoudre(PLUS_TARD);

        // Act & Assert
        assertThatExceptionOfType(TransitionInvalide.class).isThrownBy(() -> resolu.resoudre(PLUS_TARD));
    }

    @Test
    void doitFermerUnBilletResolu() {
        // Arrange
        Billet resolu = nouveau.resoudre(PLUS_TARD);

        // Act
        Billet ferme = resolu.fermer(PLUS_TARD.plusSeconds(60));

        // Assert
        assertThat(ferme.suivi().statut()).isEqualTo(StatutBillet.FERME);
        assertThat(ferme.suivi().jalons().prisEnChargeLe()).contains(PLUS_TARD);
    }

    @Test
    void doitRefuserDeFermerDeuxFois() {
        // Arrange
        Billet ferme = nouveau.fermer(PLUS_TARD);

        // Act & Assert
        assertThatExceptionOfType(TransitionInvalide.class).isThrownBy(() -> ferme.fermer(PLUS_TARD));
    }

    @Test
    void doitRefuserToutMessageSurUnBilletFerme() {
        // Arrange
        Billet ferme = nouveau.fermer(PLUS_TARD);

        // Act & Assert
        assertThatExceptionOfType(BilletFerme.class)
                .isThrownBy(() -> ferme.repondreEditeur(SoutienFabrique.message(Auteur.EDITEUR, PLUS_TARD), false));
    }

    @Test
    void doitRefuserLaReponseDuDemandeurSurUnBilletFerme() {
        // Arrange
        Billet ferme = nouveau.fermer(PLUS_TARD);

        // Act & Assert
        assertThatExceptionOfType(BilletFerme.class).isThrownBy(() -> ferme.repondreDemandeur(SoutienFabrique.message(Auteur.DEMANDEUR, PLUS_TARD)));
    }

    @Test
    void doitRefuserUneReponseDuSoutienSigneeParLeDemandeur() {
        // Act & Assert
        assertThatIllegalArgumentException()
                .isThrownBy(() -> nouveau.repondreEditeur(SoutienFabrique.message(Auteur.DEMANDEUR, PLUS_TARD), false));
    }

    @Test
    void doitRefuserToutReclassementDUnBilletFerme() {
        // Arrange
        Billet ferme = nouveau.fermer(PLUS_TARD);

        // Act & Assert
        assertThatExceptionOfType(BilletFerme.class)
                .isThrownBy(() -> ferme.reclasser(Priorite.P4, nouveau.suivi().echeances()));
    }

    @Test
    void doitBornerLeFilDUnBillet() {
        // Arrange
        Billet complet = new Billet(nouveau.id(), nouveau.signalement(), nouveau.suivi(), Stream
                .generate(() -> SoutienFabrique.message(Auteur.DEMANDEUR, PLUS_TARD)).limit(Billet.MESSAGES_MAXIMUM).toList());

        // Act & Assert
        assertThatExceptionOfType(FilComplet.class)
                .isThrownBy(() -> complet.repondreDemandeur(SoutienFabrique.message(Auteur.DEMANDEUR, PLUS_TARD)));
    }

    @Test
    void doitEtreEnRetardApresLEcheanceDePriseEnCharge() {
        // Act
        boolean enRetard = nouveau.estEnRetard(nouveau.suivi().echeances().priseEnCharge().plusSeconds(1));

        // Assert
        assertThat(enRetard).isTrue();
        assertThat(nouveau.estEnRetard(nouveau.suivi().echeances().priseEnCharge())).isFalse();
    }
}
