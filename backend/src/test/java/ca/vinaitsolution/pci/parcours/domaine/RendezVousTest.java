package ca.vinaitsolution.pci.parcours.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.domaine.entite.RendezVous;
import ca.vinaitsolution.pci.parcours.domaine.evenement.PorteurAttenduSignale;
import ca.vinaitsolution.pci.parcours.domaine.exception.RendezVousAutrePatient;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Planification;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ReferenceRendezVous;
import ca.vinaitsolution.pci.parcours.domaine.valeur.RendezVousId;
import ca.vinaitsolution.pci.parcours.domaine.valeur.StatutRendezVous;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static ca.vinaitsolution.pci.parcours.doublure.RendezVousFabrique.AUJOURDHUI;
import static ca.vinaitsolution.pci.parcours.doublure.RendezVousFabrique.DEBUT;
import static ca.vinaitsolution.pci.parcours.doublure.RendezVousFabrique.HULL;
import static ca.vinaitsolution.pci.parcours.doublure.RendezVousFabrique.planification;
import static ca.vinaitsolution.pci.parcours.doublure.RendezVousFabrique.rendezVous;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/**
 * Rendez-vous reçu d'eRDV (ST-51, CA-3 à CA-5, R-6) : versions, annulation, signalement unique par version d'un rendez-vous prévu
 * et à venir, refus d'un autre patient ; validation de la référence et de la clinique.
 */
class RendezVousTest {

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final PatientRef patient = new PatientRef(UUID.randomUUID());

    @Test
    void doitPlanifierUnRendezVousPrevuEnVersionUn() {
        // Act
        RendezVous rendezVous = rendezVous(locataire, patient, planification(DEBUT));

        // Assert
        assertThat(rendezVous.etat()).isEqualTo(new RendezVous.Etat(planification(DEBUT), StatutRendezVous.PREVU, 1, Optional.empty()));
        assertThat(rendezVous.locataire()).isEqualTo(locataire);
        assertThat(rendezVous.origine().patient()).isEqualTo(patient);
        assertThat(rendezVous.estPorteurAttendu()).isFalse();
    }

    @Test
    void doitIgnorerUnePlanificationIdentique() {
        // Arrange
        RendezVous rendezVous = rendezVous(locataire, patient, planification(DEBUT));

        // Act
        boolean estModifie = rendezVous.planifier(patient, planification(DEBUT));

        // Assert
        assertThat(estModifie).isFalse();
        assertThat(rendezVous.etat().version()).isEqualTo(1);
    }

    @Test
    void doitFaireUneNouvelleVersionAuDeplacement() {
        // Arrange
        RendezVous rendezVous = rendezVous(locataire, patient, planification(DEBUT));

        // Act
        boolean estModifie = rendezVous.planifier(patient, planification(DEBUT.plusDays(1)));

        // Assert
        assertThat(estModifie).isTrue();
        assertThat(rendezVous.etat().version()).isEqualTo(2);
        assertThat(rendezVous.etat().planification().debut()).isEqualTo(DEBUT.plusDays(1));
    }

    @Test
    void doitAnnulerUneSeuleFois() {
        // Arrange
        RendezVous rendezVous = rendezVous(locataire, patient, planification(DEBUT));
        rendezVous.annuler(patient);

        // Act
        boolean estModifie = rendezVous.annuler(patient);

        // Assert
        assertThat(estModifie).isFalse();
        assertThat(rendezVous.etat().statut()).isEqualTo(StatutRendezVous.ANNULE);
        assertThat(rendezVous.etat().version()).isEqualTo(2);
    }

    @Test
    void doitReprendreUnRendezVousAnnuleMemeALaMemePlanification() {
        // Arrange
        RendezVous rendezVous = rendezVous(locataire, patient, planification(DEBUT));
        rendezVous.annuler(patient);

        // Act
        boolean estModifie = rendezVous.planifier(patient, planification(DEBUT));

        // Assert
        assertThat(estModifie).isTrue();
        assertThat(rendezVous.etat().statut()).isEqualTo(StatutRendezVous.PREVU);
        assertThat(rendezVous.etat().version()).isEqualTo(3);
    }

    @Test
    void doitRefuserDePlanifierPourUnAutrePatient() {
        // Arrange
        RendezVous rendezVous = rendezVous(locataire, patient, planification(DEBUT));
        PatientRef autre = new PatientRef(UUID.randomUUID());

        // Act & Assert
        assertThatExceptionOfType(RendezVousAutrePatient.class).isThrownBy(() -> rendezVous.planifier(autre, planification(DEBUT)))
                .satisfies(refus -> assertThat(refus.code()).isEqualTo("parcours.rendez-vous.autre-patient"));
    }

    @Test
    void doitRefuserDAnnulerPourUnAutrePatient() {
        // Arrange
        RendezVous rendezVous = rendezVous(locataire, patient, planification(DEBUT));
        PatientRef autre = new PatientRef(UUID.randomUUID());

        // Act & Assert
        assertThatExceptionOfType(RendezVousAutrePatient.class).isThrownBy(() -> rendezVous.annuler(autre));
    }

    @Test
    void doitSignalerUneSeuleFoisParVersion() {
        // Arrange
        RendezVous rendezVous = rendezVous(locataire, patient, planification(DEBUT));
        rendezVous.signaler(AUJOURDHUI);

        // Act
        boolean deNouveau = rendezVous.signaler(AUJOURDHUI);

        // Assert
        assertThat(deNouveau).isFalse();
        assertThat(rendezVous.estPorteurAttendu()).isTrue();
        assertThat(rendezVous.etat().versionSignalee()).contains(1);
    }

    @Test
    void doitSignalerLaNouvelleVersionDUnRendezVousDeplace() {
        // Arrange
        RendezVous rendezVous = rendezVous(locataire, patient, planification(DEBUT));
        rendezVous.signaler(AUJOURDHUI);
        rendezVous.planifier(patient, planification(DEBUT.plusHours(2)));

        // Act
        boolean estSignale = rendezVous.signaler(AUJOURDHUI);

        // Assert
        assertThat(estSignale).isTrue();
        assertThat(rendezVous.etat().versionSignalee()).contains(2);
    }

    @Test
    void doitSignalerUnRendezVousDuJourMeme() {
        // Arrange
        RendezVous rendezVous = rendezVous(locataire, patient, planification(AUJOURDHUI.atTime(7, 0)));

        // Act
        boolean estSignale = rendezVous.signaler(AUJOURDHUI);

        // Assert
        assertThat(estSignale).isTrue();
    }

    @Test
    void doitNePasSignalerUnRendezVousPasse() {
        // Arrange
        RendezVous rendezVous = rendezVous(locataire, patient, planification(AUJOURDHUI.minusDays(1).atTime(23, 59)));

        // Act
        boolean estSignale = rendezVous.signaler(AUJOURDHUI);

        // Assert
        assertThat(estSignale).isFalse();
        assertThat(rendezVous.estPorteurAttendu()).isFalse();
    }

    @Test
    void doitNePasSignalerUnRendezVousAnnuleNiLeGarderAttendu() {
        // Arrange
        RendezVous rendezVous = rendezVous(locataire, patient, planification(DEBUT));
        rendezVous.signaler(AUJOURDHUI);
        rendezVous.annuler(patient);

        // Act
        boolean estSignale = rendezVous.signaler(AUJOURDHUI);

        // Assert
        assertThat(estSignale).isFalse();
        assertThat(rendezVous.estPorteurAttendu()).isFalse();
    }

    static Stream<Arguments> referencesInvalides() {
        return Stream.of(Arguments.of(" ", "RDV-1"), Arguments.of("S".repeat(31), "RDV-1"), Arguments.of("ERDV", ""),
                Arguments.of("ERDV", "R".repeat(51)));
    }

    @ParameterizedTest
    @MethodSource("referencesInvalides")
    void doitRefuserUneReferenceVideOuTropLongue(String systeme, String identifiant) {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new ReferenceRendezVous(systeme, identifiant))
                .satisfies(refus -> assertThat(refus.erreurs().getFirst().code()).isEqualTo(ReferenceRendezVous.INVALIDE));
    }

    @Test
    void doitAccepterLesBornesDeLaReference() {
        // Act
        ReferenceRendezVous reference = new ReferenceRendezVous("S".repeat(30), "R".repeat(50));

        // Assert
        assertThat(reference.identifiant()).hasSize(50);
    }

    @ParameterizedTest
    @MethodSource("cliniquesInvalides")
    void doitRefuserUneCliniqueVideOuTropLongue(String clinique) {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new Planification(DEBUT, HULL, Optional.of(clinique)))
                .satisfies(refus -> assertThat(refus.erreurs().getFirst().code()).isEqualTo(Planification.CLINIQUE_INVALIDE));
    }

    static Stream<String> cliniquesInvalides() {
        return Stream.of(" ", "C".repeat(21));
    }

    @Test
    void doitAccepterUneCliniqueAbsenteOuALaBorne() {
        // Act
        Planification sansClinique = new Planification(DEBUT, HULL, Optional.empty());

        // Assert
        assertThat(sansClinique.clinique()).isEmpty();
        assertThat(new Planification(DEBUT, HULL, Optional.of("C".repeat(20))).clinique()).contains("C".repeat(20));
    }

    @Test
    void doitPublierUnSignalementSansRenseignementSurLePatient() {
        // Arrange
        UUID id = UUID.randomUUID();

        // Act
        PorteurAttenduSignale signale = new PorteurAttenduSignale(locataire, id);

        // Assert
        assertThat(signale.rendezVous()).isEqualTo(id);
        assertThat(signale.locataire()).isEqualTo(locataire);
    }

    @Test
    void doitExigerLesElementsDuRendezVous() {
        // Arrange
        RendezVous.Etat etat = new RendezVous.Etat(planification(DEBUT), StatutRendezVous.PREVU, 1, Optional.empty());

        // Act & Assert
        assertThatNullPointerException().isThrownBy(() -> new RendezVous(new RendezVousId(UUID.randomUUID()), locataire,
                null, etat));
    }
}
