package ca.vinaitsolution.pci.surveillance.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.exception.CasNonModifiable;
import ca.vinaitsolution.pci.surveillance.domaine.exception.EtatsNonDesignes;
import ca.vinaitsolution.pci.surveillance.domaine.exception.TransitionInterdite;
import ca.vinaitsolution.pci.surveillance.domaine.exception.VersionCasPerimee;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ConstatCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DecisionCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DecisionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.OrigineCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ReglesWorkflow;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Transition;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.WorkflowCas;
import ca.vinaitsolution.pci.surveillance.doublure.SurveillanceFabrique;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** Agrégat Cas et workflow minimal (ST-02, règles 1 à 3, 5, 6, 8 ; CA-1, CA-2, CA-4, CA-6). */
class CasDomaineTest {

    private static final LocataireId LOCATAIRE = new LocataireId(UUID.randomUUID());
    private static final LocalDate CORRIGE = LocalDate.parse("2026-02-27");

    @Test
    void doitNaitreDansLEtatInitialSansDecision() {
        // Arrange
        DefinitionId definition = new DefinitionId(UUID.randomUUID());

        // Act
        Cas cas = SurveillanceFabrique.detecte(LOCATAIRE, definition);

        // Assert
        assertThat(cas.suivi()).isEqualTo(Cas.Suivi.INITIAL);
        assertThat(cas.etatCourant(SurveillanceFabrique.regles())).isEqualTo(SurveillanceFabrique.A_VALIDER);
        assertThat(cas.application()).get().extracting(application -> application.definition()).isEqualTo(definition);
    }

    /** ST-49, R-10 : un cas repris naît dans l'état du système source, en version 0, sans décision ni version de définition. */
    @Test
    void doitReprendreUnCasDansSonEtatHistoriqueSansDecision() {
        // Arrange
        OrigineCas.Reprise reprise = new OrigineCas.Reprise(SurveillanceFabrique.PILOTE, "SPI");
        Cas.Identite identite = new Cas.Identite(new CasId(UUID.randomUUID()), LOCATAIRE, new PatientRef(UUID.randomUUID()));

        // Act
        Cas cas = Cas.reprendre(identite, SurveillanceFabrique.constat(CORRIGE), new Cas.Historique(SurveillanceFabrique.EXCLU, reprise),
                SurveillanceFabrique.SIGNALE_LE);

        // Assert
        assertThat(cas.suivi()).isEqualTo(new Cas.Suivi(Optional.of(SurveillanceFabrique.EXCLU), 0));
        assertThat(cas.signalement()).isEqualTo(new Cas.Signalement(reprise, SurveillanceFabrique.SIGNALE_LE));
        assertThat(cas.etatCourant(SurveillanceFabrique.regles())).isEqualTo(SurveillanceFabrique.EXCLU);
        assertThat(cas.application()).isEmpty();
    }

    /** ST-49, R-10 : un cas repris corrige sa source puis se reprend ; il n'est pas corrigeable dans la plateforme. */
    @Test
    void doitRefuserLaCorrectionDUnCasRepris() {
        // Arrange
        Cas repris = SurveillanceFabrique.repris(LOCATAIRE);
        ConstatCas correction = SurveillanceFabrique.constat(CORRIGE);

        // Act & Assert
        assertThatExceptionOfType(CasNonModifiable.class).isThrownBy(() -> repris.corriger(correction, 0));
    }

    /** ST-49, R-10 : une décision ultérieure d'une personne suit le workflow ordinaire depuis l'état historique. */
    @Test
    void doitDeciderUnCasReprisDepuisSonEtatHistorique() {
        // Arrange
        Cas.Identite identite = new Cas.Identite(new CasId(UUID.randomUUID()), LOCATAIRE, new PatientRef(UUID.randomUUID()));
        Cas repris = Cas.reprendre(identite, SurveillanceFabrique.constat(CORRIGE), new Cas.Historique(SurveillanceFabrique.EXCLU,
                new OrigineCas.Reprise(SurveillanceFabrique.PILOTE, "SPI")), SurveillanceFabrique.SIGNALE_LE);

        // Act
        DecisionCas decision = repris.decider(SurveillanceFabrique.demande(SurveillanceFabrique.A_VALIDER), SurveillanceFabrique.regles(), 0);

        // Assert
        assertThat(decision.transition()).isEqualTo(new Transition(SurveillanceFabrique.EXCLU, SurveillanceFabrique.A_VALIDER));
        assertThat(repris.suivi().version()).isEqualTo(1);
    }

    @Test
    void doitConfirmerUnCasDetecteEnTracantLaVersionAppliquee() {
        // Arrange
        Cas cas = SurveillanceFabrique.detecte(LOCATAIRE, new DefinitionId(UUID.randomUUID()));
        DecisionCas.Demande demande = SurveillanceFabrique.demande(SurveillanceFabrique.CONFIRME);

        // Act
        DecisionCas decision = cas.decider(demande, SurveillanceFabrique.regles(), 0);

        // Assert
        assertThat(cas.suivi()).isEqualTo(new Cas.Suivi(Optional.of(SurveillanceFabrique.CONFIRME), 1));
        assertThat(decision.transition()).isEqualTo(new Transition(SurveillanceFabrique.A_VALIDER, SurveillanceFabrique.CONFIRME));
        assertThat(decision.motivation()).isEqualTo(demande.motivation());
        assertThat(decision.id()).isEqualTo(demande.id());
        assertThat(decision.cas()).isEqualTo(cas.id());
        assertThat(decision.application()).isEqualTo(cas.application());
    }

    @Test
    void doitPartirDeLEtatFixeParLaDecisionPrecedente() {
        // Arrange
        Cas cas = SurveillanceFabrique.declare(LOCATAIRE);
        cas.decider(SurveillanceFabrique.demande(SurveillanceFabrique.EXCLU), SurveillanceFabrique.regles(), 0);

        // Act
        DecisionCas decision = cas.decider(SurveillanceFabrique.demande(SurveillanceFabrique.A_VALIDER),
                SurveillanceFabrique.regles(), 1);

        // Assert
        assertThat(decision.transition().depart()).isEqualTo(SurveillanceFabrique.EXCLU);
        assertThat(decision.application()).isEmpty();
        assertThat(cas.suivi().version()).isEqualTo(2);
    }

    @Test
    void doitRefuserUneTransitionNonPrevue() {
        // Arrange
        Cas cas = SurveillanceFabrique.declare(LOCATAIRE);
        cas.decider(SurveillanceFabrique.demande(SurveillanceFabrique.CONFIRME), SurveillanceFabrique.regles(), 0);
        DecisionCas.Demande demande = SurveillanceFabrique.demande(SurveillanceFabrique.EXCLU);

        // Act & Assert
        assertThatExceptionOfType(TransitionInterdite.class)
                .isThrownBy(() -> cas.decider(demande, SurveillanceFabrique.regles(), 1));
    }

    @Test
    void doitRefuserUneDecisionSurUneVersionPerimeeAvantDeJugerLaTransition() {
        // Arrange
        Cas cas = SurveillanceFabrique.declare(LOCATAIRE);
        cas.decider(SurveillanceFabrique.demande(SurveillanceFabrique.CONFIRME), SurveillanceFabrique.regles(), 0);
        DecisionCas.Demande demande = SurveillanceFabrique.demande(SurveillanceFabrique.EXCLU);

        // Act & Assert
        assertThatExceptionOfType(VersionCasPerimee.class)
                .isThrownBy(() -> cas.decider(demande, SurveillanceFabrique.regles(), 0));
    }

    @Test
    void doitCorrigerUnCasDeclareSansDecision() {
        // Arrange
        Cas cas = SurveillanceFabrique.declare(LOCATAIRE);
        ConstatCas correction = SurveillanceFabrique.constat(CORRIGE);

        // Act
        cas.corriger(correction, 0);

        // Assert
        assertThat(cas.constat()).isEqualTo(correction);
        assertThat(cas.suivi()).isEqualTo(new Cas.Suivi(Optional.empty(), 1));
    }

    @Test
    void doitRefuserDeCorrigerUnCasDetecte() {
        // Arrange
        Cas cas = SurveillanceFabrique.detecte(LOCATAIRE, new DefinitionId(UUID.randomUUID()));
        ConstatCas correction = SurveillanceFabrique.constat(CORRIGE);

        // Act & Assert
        assertThatExceptionOfType(CasNonModifiable.class).isThrownBy(() -> cas.corriger(correction, 0));
    }

    @Test
    void doitRefuserDeCorrigerUnCasDejaDecide() {
        // Arrange
        Cas cas = SurveillanceFabrique.declare(LOCATAIRE);
        cas.decider(SurveillanceFabrique.demande(SurveillanceFabrique.CONFIRME), SurveillanceFabrique.regles(), 0);
        ConstatCas correction = SurveillanceFabrique.constat(CORRIGE);

        // Act & Assert
        assertThatExceptionOfType(CasNonModifiable.class).isThrownBy(() -> cas.corriger(correction, 1));
    }

    @Test
    void doitRefuserUneCorrectionSurUneVersionPerimee() {
        // Arrange
        Cas cas = SurveillanceFabrique.declare(LOCATAIRE);
        cas.corriger(SurveillanceFabrique.constat(CORRIGE), 0);
        ConstatCas correction = SurveillanceFabrique.constat(CORRIGE.minusDays(1));

        // Act & Assert
        assertThatExceptionOfType(VersionCasPerimee.class).isThrownBy(() -> cas.corriger(correction, 0));
    }

    @Test
    void doitConserverLesReglesQuandLeCatalogueDesEtatsNeChangePas() {
        // Arrange
        WorkflowCas workflow = SurveillanceFabrique.workflow();

        // Act
        WorkflowCas modifie = workflow.avecCatalogues(Optional.of(SurveillanceFabrique.ETATS), Optional.empty());

        // Assert
        assertThat(modifie.regles()).isEqualTo(workflow.regles());
        assertThat(modifie.estOperationnel()).isFalse();
    }

    @Test
    void doitEffacerLesReglesQuandLeCatalogueDesEtatsChange() {
        // Arrange
        WorkflowCas workflow = SurveillanceFabrique.workflow();

        // Act
        WorkflowCas modifie = workflow.avecCatalogues(Optional.of(new CatalogueRef(UUID.randomUUID())),
                Optional.of(SurveillanceFabrique.MOTIFS));

        // Assert
        assertThat(modifie.regles()).isEmpty();
        assertThat(modifie.estOperationnel()).isFalse();
        assertThat(workflow.estOperationnel()).isTrue();
    }

    @Test
    void doitExigerLeCatalogueDesEtatsAvantLesRegles() {
        // Arrange
        WorkflowCas vide = WorkflowCas.vide();

        // Act & Assert
        assertThatExceptionOfType(EtatsNonDesignes.class).isThrownBy(() -> vide.avecRegles(SurveillanceFabrique.regles()));
    }

    @Test
    void doitRefuserUneTransitionVersLeMemeEtat() {
        // Arrange
        ValeurRef etat = SurveillanceFabrique.A_VALIDER;

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new Transition(etat, etat));
    }

    @Test
    void doitRefuserPlusDeCentTransitions() {
        // Arrange
        Set<Transition> transitions = IntStream.range(0, 101).mapToObj(rang -> new Transition(SurveillanceFabrique.A_VALIDER,
                new ValeurRef(UUID.randomUUID()))).collect(Collectors.toSet());

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> new ReglesWorkflow(SurveillanceFabrique.A_VALIDER, transitions));
    }

    @Test
    void doitNePermettreQueLesTransitionsEnumerees() {
        // Arrange
        ReglesWorkflow regles = SurveillanceFabrique.regles();

        // Act
        boolean estPermise = regles.permet(SurveillanceFabrique.EXCLU, SurveillanceFabrique.A_VALIDER);

        // Assert
        assertThat(estPermise).isTrue();
        assertThat(regles.permet(SurveillanceFabrique.EXCLU, SurveillanceFabrique.CONFIRME)).isFalse();
        assertThat(regles.permet(SurveillanceFabrique.CONFIRME, SurveillanceFabrique.A_VALIDER)).isFalse();
    }

    @ParameterizedTest
    @MethodSource("nullites")
    void doitRefuserUneValeurObligatoireAbsente(ThrowingCallable construction) {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(construction);
    }

    static Stream<ThrowingCallable> nullites() {
        Cas cas = SurveillanceFabrique.declare(LOCATAIRE);
        DecisionCas decision = SurveillanceFabrique.declare(LOCATAIRE)
                .decider(SurveillanceFabrique.demande(SurveillanceFabrique.CONFIRME), SurveillanceFabrique.regles(), 0);
        DecisionCas.Motivation motivation = decision.motivation();
        ValeurRef etat = SurveillanceFabrique.A_VALIDER;
        Cas.Identite identite = cas.identite();
        Cas.Signalement signalement = cas.signalement();
        return Stream.of(() -> new OrigineCas.Detection(null), () -> new OrigineCas.Declaration(null),
                () -> new ConstatCas(null, Optional.empty(), CORRIGE), () -> new ConstatCas(etat, null, CORRIGE),
                () -> new ConstatCas(etat, Optional.empty(), null), () -> new Transition(null, etat), () -> new Transition(etat, null),
                () -> new ReglesWorkflow(null, Set.of()),
                () -> new WorkflowCas(null, Optional.empty(), Optional.empty()),
                () -> new WorkflowCas(Optional.empty(), null, Optional.empty()),
                () -> new WorkflowCas(Optional.empty(), Optional.empty(), null), () -> new DecisionId(null),
                () -> new DecisionCas.Demande(null, etat, motivation), () -> new DecisionCas.Demande(decision.id(), null, motivation),
                () -> new DecisionCas.Demande(decision.id(), etat, null),
                () -> new DecisionCas.Motivation(null, motivation.auteur(), motivation.decideLe()),
                () -> new DecisionCas.Motivation(etat, null, motivation.decideLe()),
                () -> new DecisionCas.Motivation(etat, motivation.auteur(), null),
                () -> new DecisionCas(null, cas.id(), decision.transition(), motivation, Optional.empty()),
                () -> new DecisionCas(decision.id(), null, decision.transition(), motivation, Optional.empty()),
                () -> new DecisionCas(decision.id(), cas.id(), null, motivation, Optional.empty()),
                () -> new DecisionCas(decision.id(), cas.id(), decision.transition(), null, Optional.empty()),
                () -> new DecisionCas(decision.id(), cas.id(), decision.transition(), motivation, null),
                () -> new Cas.Identite(null, LOCATAIRE, identite.patient()),
                () -> new Cas.Identite(identite.id(), null, identite.patient()),
                () -> new Cas.Identite(identite.id(), LOCATAIRE, null),
                () -> new Cas.Signalement(null, signalement.signaleLe()), () -> new Cas.Signalement(signalement.origine(), null),
                () -> new Cas.Suivi(null, 0),
                () -> new Cas(null, signalement, cas.constat(), Cas.Suivi.INITIAL),
                () -> new Cas(identite, null, cas.constat(), Cas.Suivi.INITIAL),
                () -> new Cas(identite, signalement, null, Cas.Suivi.INITIAL),
                () -> new Cas(identite, signalement, cas.constat(), null),
                () -> SurveillanceFabrique.declare(LOCATAIRE).corriger(null, 0),
                () -> new Cas.Identite(new CasId(UUID.randomUUID()), LOCATAIRE, new PatientRef(null)),
                () -> new OrigineCas.Reprise(null, "SPI"), () -> new OrigineCas.Reprise(SurveillanceFabrique.PILOTE, null),
                () -> new Cas.Historique(null, new OrigineCas.Reprise(SurveillanceFabrique.PILOTE, "SPI")),
                () -> new Cas.Historique(SurveillanceFabrique.EXCLU, null));
    }
}
